package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo01.dto.StaffQueryDTO;
import com.example.demo01.dto.StaffCreateDTO;
import com.example.demo01.dto.StaffUpdateDTO;
import com.example.demo01.mapper.StaffMapper;
import com.example.demo01.service.StaffService;
import com.example.demo01.service.RestaurantsService;
import com.example.demo01.util.PasswordEncoder;
import com.example.demo01.util.StaffCodeGenerator;
import com.entity.user.WindowStaffUsers;
import com.entity.canteen.Restaurants;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 员工管理服务实现类
 * 
 * @author Admin
 * @since 2024-12-19
 */
@Service
@Transactional
public class StaffServiceImpl extends ServiceImpl<StaffMapper, WindowStaffUsers> implements StaffService {

    private static final Logger log = LoggerFactory.getLogger(StaffServiceImpl.class);

    @Autowired
    private StaffMapper staffMapper;

    @Autowired
    private StaffCodeGenerator staffCodeGenerator;
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private RestaurantsService restaurantsService;

    /**
     * 分页查询员工列表
     * 
     * @param queryDTO 查询条件
     * @return 员工分页数据
     */
    @Override
    public IPage<WindowStaffUsers> getStaffPage(StaffQueryDTO queryDTO) {
        Page<WindowStaffUsers> page = new Page<>(queryDTO.getPage(), queryDTO.getLimit());
        
        LambdaQueryWrapper<WindowStaffUsers> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索（姓名、工号、手机号）
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(WindowStaffUsers::getRealName, queryDTO.getKeyword())
                           .or().like(WindowStaffUsers::getStaffId, queryDTO.getKeyword())
                           .or().like(WindowStaffUsers::getPhone, queryDTO.getKeyword()));
        }
        
        // 状态筛选
        if (queryDTO.getStatus() != null) {
            wrapper.eq(WindowStaffUsers::getStatus, queryDTO.getStatus());
        }
        
        // 餐厅筛选
        if (queryDTO.getRestaurantId() != null) {
            wrapper.eq(WindowStaffUsers::getRestaurantId, queryDTO.getRestaurantId());
        }
        
        // 窗口筛选
        if (queryDTO.getWindowId() != null) {
            wrapper.eq(WindowStaffUsers::getWindowId, queryDTO.getWindowId());
        }
        
        // 性别筛选
        if (queryDTO.getGender() != null) {
            wrapper.eq(WindowStaffUsers::getGender, queryDTO.getGender());
        }
        
        // 时间范围筛选可以在未来扩展
        
        // 排除软删除的记录
        wrapper.isNull(WindowStaffUsers::getDeletedAt);
        
        // 排序
        wrapper.orderByDesc(WindowStaffUsers::getCreatedAt);
        
        return this.page(page, wrapper);
    }

    /**
     * 分页查询员工列表（包含关联信息）
     * 
     * @param queryDTO 查询条件
     * @return 员工分页数据（包含餐厅名、窗口名、楼层名等关联信息）
     */
    @Override
    public IPage<Map<String, Object>> getStaffPageWithDetails(StaffQueryDTO queryDTO) {
        Page<WindowStaffUsers> page = new Page<>(queryDTO.getPage(), queryDTO.getLimit());
        return staffMapper.selectStaffPageWithDetails(page, queryDTO);
    }

    /**
     * 手动分页查询员工列表（包含关联信息）
     * 禁用自动count查询，手动执行count统计
     * 
     * @param queryDTO 查询条件
     * @return 员工分页数据（包含餐厅名、窗口名、楼层名等关联信息）
     */
    @Override
    public IPage<Map<String, Object>> getStaffPageWithDetailsManual(StaffQueryDTO queryDTO) {
        // 创建分页对象，禁用自动count查询
        Page<Map<String, Object>> page = new Page<>(queryDTO.getPage(), queryDTO.getLimit());
        page.setSearchCount(false); // 禁用MyBatis-Plus自动count查询
        
        // 手动执行count查询获取总数
        Long total = staffMapper.countStaffWithDetails(queryDTO);
        
        // 计算开始索引
        long startIndex = (queryDTO.getPage() - 1) * queryDTO.getLimit();
        
        // 使用专门的带分页参数的方法查询数据
        List<Map<String, Object>> records = staffMapper.selectStaffListForManualPaging(queryDTO, startIndex, queryDTO.getLimit());
        
        // 设置结果
        page.setRecords(records);
        page.setTotal(total);
        
        return page;
    }

    /**
     * 获取员工详情
     * 
     * @param id 员工ID
     * @return 员工详情
     */
    @Override
    public WindowStaffUsers getStaffDetail(Long id) {
        return this.getById(id);
    }

    /**
     * 创建员工
     * 
     * @param createDTO 员工创建数据
     * @return 创建的员工信息
     */
    @Override
    public WindowStaffUsers createStaff(StaffCreateDTO createDTO) {
        // 自动生成username（如果为空）
        String username = createDTO.getUsername();
        if (!StringUtils.hasText(username)) {
            username = generateUsername(createDTO.getRealName(), createDTO.getPhone());
        }
        
        // 检查用户名是否已存在
        if (this.isUsernameExists(username)) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查工号是否已存在
        if (StringUtils.hasText(createDTO.getStaffId()) && this.isStaffIdExists(createDTO.getStaffId())) {
            throw new RuntimeException("工号已存在");
        }
        
        // 检查手机号是否已存在
        if (StringUtils.hasText(createDTO.getPhone()) && this.isPhoneExists(createDTO.getPhone())) {
            throw new RuntimeException("手机号已存在");
        }
        
        // 验证必填字段
        if (!StringUtils.hasText(createDTO.getRealName())) {
            throw new RuntimeException("真实姓名不能为空");
        }
        
        WindowStaffUsers staff = new WindowStaffUsers();
        BeanUtils.copyProperties(createDTO, staff);
        
        // 设置生成的username
        staff.setUsername(username);
        
        // 处理入职日期转换（String -> Date），如果没有传入则自动设置为当前时间
        if (StringUtils.hasText(createDTO.getHireDate())) {
            try {
                staff.setHireDate(parseDate(createDTO.getHireDate()));
            } catch (Exception e) {
                throw new RuntimeException("入职日期格式错误，请使用YYYY-MM-DD格式");
            }
        } else {
            // 如果没有传入入职日期，自动设置为当前时间
            staff.setHireDate(new Date());
        }
        
        // 自动生成工号（使用新的工号生成器）
        if (!StringUtils.hasText(staff.getStaffId())) {
            Long restaurantId = createDTO.getRestaurantId();
            if (restaurantId == null) {
                restaurantId = 1L; // 默认餐厅ID
            }
            staff.setStaffId(staffCodeGenerator.generateStaffCode(restaurantId));
        }
        
        staff.setStatus(createDTO.getStatus()); //传入员工状态
        staff.setCreatedAt(new Date());
        staff.setUpdatedAt(new Date());
        
        // 密码加密（实际项目中应使用BCrypt等）
        if (StringUtils.hasText(createDTO.getPassword())) {
            staff.setPassword(encryptPassword(createDTO.getPassword()));
        } else {
            staff.setPassword(encryptPassword("123456")); // 默认密码
        }
        
        this.save(staff);
        return staff;
    }

    /**
     * 更新员工信息
     * 
     * @param id 员工ID
     * @param updateDTO 员工更新数据
     * @return 更新后的员工信息
     */
    @Override
    public WindowStaffUsers updateStaff(Long id, StaffUpdateDTO updateDTO) {
        WindowStaffUsers staff = this.getById(id);
        if (staff == null) {
            throw new RuntimeException("员工不存在");
        }
        
        // 检查手机号是否被其他用户使用
        if (StringUtils.hasText(updateDTO.getPhone()) && !updateDTO.getPhone().equals(staff.getPhone())) {
            if (this.isPhoneExistsExcludeId(updateDTO.getPhone(), id)) {
                throw new RuntimeException("手机号已被其他用户使用");
            }
        }
        
        // 保存原始值
        String originalUsername = staff.getUsername();
        String originalStaffId = staff.getStaffId();
        String originalPassword = staff.getPassword();
        Date originalCreatedAt = staff.getCreatedAt();
        
        // 复制更新的属性（排除关键字段和入职日期，入职日期后续单独处理）
        BeanUtils.copyProperties(updateDTO, staff, "id", "username", "staffId", "password", "createdAt", "hireDate");
        
        // 确保关键字段不被意外覆盖
        staff.setUsername(originalUsername);
        staff.setStaffId(originalStaffId);
        staff.setPassword(originalPassword);
        staff.setCreatedAt(originalCreatedAt);
        staff.setUpdatedAt(new Date());
        
        // 处理入职日期转换（String -> Date），只有在明确传入新日期时才更新
        if (StringUtils.hasText(updateDTO.getHireDate())) {
            try {
                staff.setHireDate(parseDate(updateDTO.getHireDate()));
            } catch (Exception e) {
                throw new RuntimeException("入职日期格式错误，请使用YYYY-MM-DD格式");
            }
        }
        // 注意：如果updateDTO.getHireDate()为空，则保持原有的入职日期不变
        
        // 数据一致性检查：如果前端明确传递了餐厅ID，则使用前端的值
        if (updateDTO.getRestaurantId() != null) {
            staff.setRestaurantId(updateDTO.getRestaurantId());
        }
        
        this.updateById(staff);
        return staff;
    }

    /**
     * 删除员工（软删除）
     * 
     * @param id 员工ID
     * @return 是否删除成功
     */
    @Override
    public boolean deleteStaff(Long id) {
        WindowStaffUsers staff = this.getById(id);
        if (staff == null) {
            return false;
        }
        
        // 软删除：设置状态为已删除
        staff.setStatus(0);
        staff.setUpdatedAt(new Date());
        
        return this.updateById(staff);
    }

    /**
     * 批量删除员工
     * 
     * @param ids 员工ID列表
     * @return 删除的员工数量
     */
    @Override
    public int batchDeleteStaff(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        
        List<WindowStaffUsers> staffList = new ArrayList<>();
        for (Long id : ids) {
            WindowStaffUsers staff = new WindowStaffUsers();
            staff.setId(id);
            staff.setStatus(0);
            staff.setUpdatedAt(new Date());
            staffList.add(staff);
        }
        
        this.updateBatchById(staffList);
        return ids.size();
    }

    /**
     * 更新员工状态
     * 
     * @param id 员工ID
     * @param status 状态(0:禁用,1:启用)
     * @return 是否更新成功
     */
    @Override
    public boolean updateStaffStatus(Long id, Integer status) {
        WindowStaffUsers staff = new WindowStaffUsers();
        staff.setId(id);
        staff.setStatus(status);
        staff.setUpdatedAt(new Date());
        
        return this.updateById(staff);
    }

    /**
     * 重置员工密码
     * 
     * @param id 员工ID
     * @return 新密码
     */
    @Override
    public String resetPassword(Long id) {
        String newPassword = "123456"; // 默认密码
        
        WindowStaffUsers staff = new WindowStaffUsers();
        staff.setId(id);
        staff.setPassword(encryptPassword(newPassword));
        staff.setUpdatedAt(new Date());
        
        this.updateById(staff);
        return newPassword;
    }

    /**
     * 获取员工角色列表
     * 
     * @return 角色列表
     */
    @Override
    public List<Map<String, Object>> getStaffRoles() {
        List<Map<String, Object>> roles = new ArrayList<>();
        
        // 模拟角色数据
        roles.add(createRoleMap("manager", "窗口经理"));
        roles.add(createRoleMap("chef", "厨师"));
        roles.add(createRoleMap("waiter", "服务员"));
        roles.add(createRoleMap("cashier", "收银员"));
        
        return roles;
    }

    /**
     * 获取部门列表
     * 
     * @return 部门列表
     */
    @Override
    public List<Map<String, Object>> getStaffDepartments() {
        List<Map<String, Object>> departments = new ArrayList<>();
        
        // 模拟部门数据
        departments.add(createDepartmentMap("food", "餐饮部"));
        departments.add(createDepartmentMap("admin", "管理部"));
        departments.add(createDepartmentMap("finance", "财务部"));
        departments.add(createDepartmentMap("logistics", "后勤部"));
        
        return departments;
    }



    /**
     * 导出员工数据
     * 
     * @param queryDTO 查询条件
     * @param response HTTP响应
     */
    @Override
    public void exportStaff(StaffQueryDTO queryDTO, HttpServletResponse response) {
        try {
            // 设置导出参数，获取全部数据
            queryDTO.setPage(1);
            queryDTO.setLimit(Integer.MAX_VALUE);
            
            IPage<Map<String, Object>> staffPage = this.getStaffPageWithDetails(queryDTO);
            List<Map<String, Object>> staffList = staffPage.getRecords();
            
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("员工数据");
            
            // 创建表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"工号", "姓名", "性别", "手机号", "邮箱", "身份证号", "所属餐厅", "所属楼层", "所属窗口", "月薪", "入职日期", "工作状态"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000); // 设置列宽
            }
            
            // 创建数据行
            for (int i = 0; i < staffList.size(); i++) {
                Row row = sheet.createRow(i + 1);
                Map<String, Object> staff = staffList.get(i);
                
                // 工号
                Cell cell0 = row.createCell(0);
                cell0.setCellValue(staff.get("staff_id") != null ? staff.get("staff_id").toString() : "");
                
                // 姓名
                Cell cell1 = row.createCell(1);
                cell1.setCellValue(staff.get("real_name") != null ? staff.get("real_name").toString() : "");
                
                // 性别
                Cell cell2 = row.createCell(2);
                Object gender = staff.get("gender");
                String genderStr = "";
                if (gender != null) {
                    int genderValue = Integer.parseInt(gender.toString());
                    genderStr = genderValue == 1 ? "男" : genderValue == 2 ? "女" : "未知";
                }
                cell2.setCellValue(genderStr);
                
                // 手机号
                Cell cell3 = row.createCell(3);
                cell3.setCellValue(staff.get("phone") != null ? staff.get("phone").toString() : "");
                
                // 邮箱
                Cell cell4 = row.createCell(4);
                cell4.setCellValue(staff.get("email") != null ? staff.get("email").toString() : "");
                
                // 身份证号
                Cell cell5 = row.createCell(5);
                cell5.setCellValue(staff.get("id_card") != null ? staff.get("id_card").toString() : "");
                
                // 所属餐厅
                Cell cell6 = row.createCell(6);
                cell6.setCellValue(staff.get("restaurant_name") != null ? staff.get("restaurant_name").toString() : "未分配");
                
                // 所属楼层
                Cell cell7 = row.createCell(7);
                cell7.setCellValue(staff.get("floor_name") != null ? staff.get("floor_name").toString() : "未分配");
                
                // 所属窗口
                Cell cell8 = row.createCell(8);
                cell8.setCellValue(staff.get("window_name") != null ? staff.get("window_name").toString() : "未分配");
                
                // 月薪
                Cell cell9 = row.createCell(9);
                cell9.setCellValue(staff.get("salary") != null ? staff.get("salary").toString() : "0");
                
                // 入职日期
                Cell cell10 = row.createCell(10);
                cell10.setCellValue(staff.get("hire_date") != null ? staff.get("hire_date").toString() : "");
                
                // 工作状态
                Cell cell11 = row.createCell(11);
                Object status = staff.get("status");
                String statusStr = "";
                if (status != null) {
                    int statusValue = Integer.parseInt(status.toString());
                    statusStr = statusValue == 1 ? "在职" : "禁用";
                }
                cell11.setCellValue(statusStr);
            }
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=staff_export_" + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx");
            
            // 写入响应
            workbook.write(response.getOutputStream());
            workbook.close();
            
        } catch (Exception e) {
            throw new RuntimeException("导出失败: " + e.getMessage(), e);
        }
    }

    /**
     * 下载导入模板
     * 
     * @param response HTTP响应
     */
    @Override
    public void downloadTemplate(HttpServletResponse response) {
        try {
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("员工导入模板");
            
            // 创建表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            
            // 创建说明样式
            CellStyle noteStyle = workbook.createCellStyle();
            noteStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            noteStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font noteFont = workbook.createFont();
            noteFont.setColor(IndexedColors.RED.getIndex());
            noteStyle.setFont(noteFont);
            
            // 创建文本格式样式（用于身份证号和手机号列）
            CellStyle textStyle = workbook.createCellStyle();
            DataFormat dataFormat = workbook.createDataFormat();
            textStyle.setDataFormat(dataFormat.getFormat("@")); // "@"表示文本格式
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"员工姓名*", "身份证号*", "手机号*", "邮箱", "性别*", "所属餐厅", "所属楼层", "所属窗口", "入职状态*"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000); // 设置列宽
            }
            
            // 创建说明行
            Row noteRow = sheet.createRow(1);
            String[] notes = {
                "必填，真实姓名", 
                "必填，18位身份证号（文本格式）", 
                "必填，11位手机号（文本格式）", 
                "邮箱地址，可选", 
                "必填，男/女", 
                "餐厅名称，可选", 
                "楼层名称，可选", 
                "窗口名称，可选", 
                "必填，在职/禁用"
            };
            
            for (int i = 0; i < notes.length; i++) {
                Cell cell = noteRow.createCell(i);
                cell.setCellValue(notes[i]);
                cell.setCellStyle(noteStyle);
            }
            
            // 创建示例数据行
            Row exampleRow = sheet.createRow(2);
            String[] examples = {
                "张三", 
                "110101199001011234", 
                "13800138000", 
                "zhangsan@example.com", 
                "男", 
                "第一餐厅", 
                "第一楼", 
                "螺狮粉", 
                "在职"
            };
            
            for (int i = 0; i < examples.length; i++) {
                Cell cell = exampleRow.createCell(i);
                cell.setCellValue(examples[i]);
                
                // 为身份证号（列1）和手机号（列2）设置文本格式
                if (i == 1 || i == 2) {
                    cell.setCellStyle(textStyle);
                }
            }
            
            // 为身份证号和手机号列设置文本格式（防止Excel自动格式化为数字）
            sheet.setDefaultColumnStyle(1, textStyle); // 身份证号列
            sheet.setDefaultColumnStyle(2, textStyle); // 手机号列
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=staff_import_template.xlsx");
            
            // 写入响应
            workbook.write(response.getOutputStream());
            workbook.close();
            
        } catch (Exception e) {
            throw new RuntimeException("下载模板失败: " + e.getMessage(), e);
        }
    }

    /**
     * 批量导入员工
     * 
     * @param file Excel文件
     * @return 导入结果
     */
    @Override
    public Map<String, Object> batchImport(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> errorMessages = new ArrayList<>();
        Long restaurantId = null; // 在方法开始处声明
        
        try {
            InputStream inputStream = file.getInputStream();
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            
            // 从第3行开始读取数据（第1行是表头，第2行是说明，第3行是示例）
            for (int i = 3; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    // 解析行数据（按新模板字段顺序：员工姓名*、身份证号*、手机号*、邮箱、性别*、所属餐厅、所属楼层、所属窗口、入职状态*）
                    String realName = getCellValue(row.getCell(0));
                    String idCard = getCellValue(row.getCell(1));
                    String phone = getCellValue(row.getCell(2));
                    String email = getCellValue(row.getCell(3));
                    String genderStr = getCellValue(row.getCell(4));
                    String restaurantName = getCellValue(row.getCell(5));
                    String floorName = getCellValue(row.getCell(6));
                    String windowName = getCellValue(row.getCell(7));
                    String statusStr = getCellValue(row.getCell(8));
                    
                    // 验证必填字段
                    if (!StringUtils.hasText(realName)) {
                        errorMessages.add("第" + (i + 1) + "行：员工姓名不能为空");
                        failCount++;
                        continue;
                    }
                    
                    if (!StringUtils.hasText(idCard)) {
                        errorMessages.add("第" + (i + 1) + "行：身份证号不能为空");
                        failCount++;
                        continue;
                    }
                    
                    if (!StringUtils.hasText(phone)) {
                        errorMessages.add("第" + (i + 1) + "行：手机号不能为空");
                        failCount++;
                        continue;
                    }
                    
                    if (!StringUtils.hasText(genderStr)) {
                        errorMessages.add("第" + (i + 1) + "行：性别不能为空");
                        failCount++;
                        continue;
                    }
                    
                    if (!StringUtils.hasText(statusStr)) {
                        errorMessages.add("第" + (i + 1) + "行：入职状态不能为空");
                        failCount++;
                        continue;
                    }
                    
                    // 验证手机号唯一性
                    if (isPhoneExists(phone)) {
                        errorMessages.add("第" + (i + 1) + "行：手机号已存在");
                        failCount++;
                        continue;
                    }
                    
                    // 创建员工对象
                    WindowStaffUsers staff = new WindowStaffUsers();
                    staff.setRealName(realName);
                    staff.setPhone(phone);
                    
                    // 处理性别
                    if (StringUtils.hasText(genderStr)) {
                        if ("男".equals(genderStr)) {
                            staff.setGender(1);
                        } else if ("女".equals(genderStr)) {
                            staff.setGender(2);
                        } else {
                            staff.setGender(1); // 默认男
                        }
                    } else {
                        staff.setGender(1);
                    }
                    
                    // 处理邮箱
                    if (StringUtils.hasText(email)) {
                        staff.setEmail(email);
                    }
                    
                    // 处理身份证号
                    if (StringUtils.hasText(idCard)) {
                        staff.setIdCard(idCard);
                    }
                    
                    // 设置默认月薪为0（新模板中不包含月薪字段）
                            staff.setSalary(java.math.BigDecimal.ZERO);
                    
                    // 设置默认入职日期为当前日期（新模板中不包含入职日期字段）
                    staff.setHireDate(new Date());
                    
                    // 处理餐厅分配（根据餐厅名称查找餐厅ID）
                    if (StringUtils.hasText(restaurantName)) {
                        restaurantId = findRestaurantIdByName(restaurantName);
                        if (restaurantId != null) {
                            staff.setRestaurantId(restaurantId);
                    } else {
                            errorMessages.add("第" + (i + 1) + "行：找不到名为'" + restaurantName + "'的餐厅");
                            failCount++;
                            continue;
                        }
                    }
                    
                    // 处理楼层和窗口
                    Long floorId = null;
                    Long windowId = null;
                    
                    if (StringUtils.hasText(floorName)) {
                        // 根据楼层名称查找楼层ID
                        floorId = findFloorIdByName(restaurantId, floorName);
                        if (floorId == null) {
                            log.warn("第{}行：找不到名为'{}'的楼层", i + 1, floorName);
                        }
                    }
                    
                    if (StringUtils.hasText(windowName)) {
                        // 根据窗口名称查找窗口ID
                        windowId = findWindowIdByName(restaurantId, windowName, floorId);
                        if (windowId != null) {
                            staff.setWindowId(windowId);
                        } else {
                            log.warn("第{}行：找不到名为'{}'的窗口", i + 1, windowName);
                        }
                    }
                    
                    // 处理入职状态
                    if (StringUtils.hasText(statusStr)) {
                        if ("在职".equals(statusStr)) {
                            staff.setStatus(1);
                        } else if ("禁用".equals(statusStr)) {
                            staff.setStatus(0);
                        } else {
                            staff.setStatus(1); // 默认在职
                        }
                    } else {
                        staff.setStatus(1); // 默认在职
                    }
                    
                    // 生成其他必要字段
                    staff.setStaffId(generateStaffId());
                    staff.setUsername(generateUsername(realName, phone));
                    staff.setPassword(encryptPassword("123456")); // 默认密码
                    staff.setCreatedAt(new Date());
                    staff.setUpdatedAt(new Date());
                    
                    // 保存员工
                    this.save(staff);
                    successCount++;
                    
                } catch (Exception e) {
                    errorMessages.add("第" + (i + 1) + "行：" + e.getMessage());
                    failCount++;
                }
            }
            
            workbook.close();
            inputStream.close();
            
        } catch (Exception e) {
            throw new RuntimeException("文件解析失败: " + e.getMessage(), e);
        }
        
        result.put("success", successCount);
        result.put("failed", failCount);
        result.put("message", "导入完成，成功" + successCount + "条，失败" + failCount + "条");
        result.put("errors", errorMessages);
        
        return result;
    }
    
    /**
     * 获取Excel单元格值
     */
    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        
        switch (cell.getCellType()) {
            case STRING:
                String stringValue = cell.getStringCellValue().trim();
                // 清理字符串中的千位分隔符（适用于身份证号、手机号等）
                return stringValue.replaceAll(",", "");
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return DateTimeFormatter.ofPattern("yyyy-MM-dd").format(
                        cell.getDateCellValue().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate());
                } else {
                    // 处理数字，去掉小数点和千位分隔符
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == (long) numericValue) {
                        // 对于整数，直接转换为长整型字符串（避免科学计数法）
                        return String.format("%.0f", numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    // ================ 私有方法 ================
    
    /**
     * 检查用户名是否存在
     */
    private boolean isUsernameExists(String username) {
        if (!StringUtils.hasText(username)) {
            return false;
        }
        
        LambdaQueryWrapper<WindowStaffUsers> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WindowStaffUsers::getUsername, username);
        return this.count(wrapper) > 0;
    }
    
    /**
     * 检查工号是否存在
     */
    private boolean isStaffIdExists(String staffId) {
        LambdaQueryWrapper<WindowStaffUsers> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WindowStaffUsers::getStaffId, staffId);
        return this.count(wrapper) > 0;
    }
    
    /**
     * 检查手机号是否存在
     */
    private boolean isPhoneExists(String phone) {
        LambdaQueryWrapper<WindowStaffUsers> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WindowStaffUsers::getPhone, phone);
        return this.count(wrapper) > 0;
    }
    
    /**
     * 检查手机号是否被其他用户使用（排除指定ID）
     */
    private boolean isPhoneExistsExcludeId(String phone, Long excludeId) {
        LambdaQueryWrapper<WindowStaffUsers> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WindowStaffUsers::getPhone, phone)
               .ne(WindowStaffUsers::getId, excludeId);
        return this.count(wrapper) > 0;
    }
    
    /**
     * 生成员工工号
     */
    private String generateStaffId() {
        // 简单的工号生成逻辑：STAFF + 时间戳后6位
        String timestamp = String.valueOf(System.currentTimeMillis());
        return "STAFF" + timestamp.substring(timestamp.length() - 6);
    }
    
    /**
     * 生成用户名
     */
    private String generateUsername(String realName, String phone) {
        String baseUsername = "";
        
        // 优先使用realName生成username
        if (StringUtils.hasText(realName)) {
            // 移除空格并转换为拼音或英文（简化处理，实际项目中可使用拼音库）
            baseUsername = realName.replaceAll("\\s+", "").toLowerCase();
            // 如果包含中文，使用phone的后4位
            if (baseUsername.matches(".*[\\u4e00-\\u9fa5].*")) {
                baseUsername = "user";
            }
        }
        
        // 如果realName不可用，使用phone
        if (!StringUtils.hasText(baseUsername) && StringUtils.hasText(phone)) {
            baseUsername = "user" + phone.substring(Math.max(0, phone.length() - 4));
        }
        
        // 如果都不可用，使用默认前缀
        if (!StringUtils.hasText(baseUsername)) {
            baseUsername = "user";
        }
        
        // 添加时间戳确保唯一性
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(7);
        String candidateUsername = baseUsername + timestamp;
        
        // 确保用户名唯一（最多尝试3次）
        int attempts = 0;
        while (this.isUsernameExists(candidateUsername) && attempts < 3) {
            attempts++;
            timestamp = String.valueOf(System.currentTimeMillis()).substring(7);
            candidateUsername = baseUsername + timestamp + attempts;
        }
        
        return candidateUsername;
    }
    
    /**
     * 密码加密
     */
    private String encryptPassword(String password) {

        return passwordEncoder.encode(password);
    }
    
    /**
     * 创建角色Map
     */
    private Map<String, Object> createRoleMap(String value, String label) {
        Map<String, Object> role = new HashMap<>();
        role.put("value", value);
        role.put("label", label);
        return role;
    }
    
    /**
     * 创建部门Map
     */
    private Map<String, Object> createDepartmentMap(String value, String label) {
        Map<String, Object> department = new HashMap<>();
        department.put("value", value);
        department.put("label", label);
        return department;
    }
    


    /**
     * 根据窗口ID获取餐厅ID
     * 
     * @param windowId 窗口ID
     * @return 餐厅ID
     */
    private Long getRestaurantIdByWindowId(Long windowId) {
        if (windowId == null) {
            return null;
        }
        
        try {
            // 查询窗口信息获取餐厅ID
            Map<String, Object> windowInfo = staffMapper.selectWindowInfoById(windowId);
            if (windowInfo != null && windowInfo.get("restaurant_id") != null) {
                return (Long) windowInfo.get("restaurant_id");
            }
        } catch (Exception e) {
            // 记录日志但不抛出异常，避免影响正常流程
            System.err.println("获取窗口餐厅信息失败: " + e.getMessage());
        }
        
        return null;
    }

    /**
     * 解析日期字符串
     * 
     * @param dateStr 日期字符串（支持多种格式）
     * @return Date对象
     */
    private Date parseDate(String dateStr) {
        if (!StringUtils.hasText(dateStr)) {
            return null;
        }
        
        try {
            // 支持多种日期格式
            java.text.SimpleDateFormat[] formats = {
                new java.text.SimpleDateFormat("yyyy-MM-dd"),
                new java.text.SimpleDateFormat("yyyy/MM/dd"),
                new java.text.SimpleDateFormat("yyyy.MM.dd"),
                new java.text.SimpleDateFormat("yyyy-M-d"),
                new java.text.SimpleDateFormat("yyyy/M/d"),
                new java.text.SimpleDateFormat("yyyy.M.d")
            };
            
            for (java.text.SimpleDateFormat format : formats) {
                try {
                    return format.parse(dateStr);
                } catch (java.text.ParseException ignored) {
                    // 尝试下一种格式
                }
            }
            
            throw new RuntimeException("不支持的日期格式: " + dateStr);
        } catch (Exception e) {
            throw new RuntimeException("日期解析失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据餐厅名称查找餐厅ID
     */
    private Long findRestaurantIdByName(String restaurantName) {
        try {
            if (!StringUtils.hasText(restaurantName)) {
                return null;
            }
            
            // 使用RestaurantsService查询餐厅
            List<Restaurants> restaurants = restaurantsService.list(
                new LambdaQueryWrapper<Restaurants>()
                    .eq(Restaurants::getName, restaurantName.trim())
                    .eq(Restaurants::getStatus, 1)
            );
            
            return restaurants.isEmpty() ? null : restaurants.get(0).getId();
        } catch (Exception e) {
            log.error("查找餐厅ID失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 根据楼层名称查找楼层ID
     */
    private Long findFloorIdByName(Long restaurantId, String floorName) {
        try {
            if (restaurantId == null || !StringUtils.hasText(floorName)) {
                return null;
            }
            
            // 使用原生SQL查询楼层
            String sql = "SELECT id FROM restaurant_floors WHERE restaurant_id = ? AND name = ? AND status = 1";
            List<Map<String, Object>> results = staffMapper.executeDynamicSql(sql, restaurantId, floorName.trim());
            
            if (!results.isEmpty()) {
                Object id = results.get(0).get("id");
                return id instanceof Number ? ((Number) id).longValue() : null;
            }
            
            return null;
        } catch (Exception e) {
            log.error("查找楼层ID失败: restaurantId={}, floorName={}, error={}", restaurantId, floorName, e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 根据窗口名称查找窗口ID
     */
    private Long findWindowIdByName(Long restaurantId, String windowName, Long floorId) {
        try {
            if (restaurantId == null || !StringUtils.hasText(windowName)) {
                return null;
            }
            
            // 构建查询SQL
            StringBuilder sql = new StringBuilder("SELECT id FROM windows WHERE restaurant_id = ? AND name = ? AND status = 1");
            List<Object> params = new ArrayList<>();
            params.add(restaurantId);
            params.add(windowName.trim());
            
            // 如果有楼层ID，添加楼层条件
            if (floorId != null) {
                sql.append(" AND floor_id = ?");
                params.add(floorId);
            }
            
            List<Map<String, Object>> results = staffMapper.executeDynamicSql(sql.toString(), params.toArray());
            
            if (!results.isEmpty()) {
                Object id = results.get(0).get("id");
                return id instanceof Number ? ((Number) id).longValue() : null;
            }
            
            return null;
        } catch (Exception e) {
            log.error("查找窗口ID失败: restaurantId={}, windowName={}, floorId={}, error={}", 
                     restaurantId, windowName, floorId, e.getMessage(), e);
            return null;
        }
    }
} 