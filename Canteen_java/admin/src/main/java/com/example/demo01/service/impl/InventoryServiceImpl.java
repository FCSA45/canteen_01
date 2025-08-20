package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo01.dto.DictionaryItemDTO;
import com.example.demo01.dto.InventoryDTO;
import com.example.demo01.dto.RestockDTO;
import com.example.demo01.mapper.MaterialRecordsMapper;
import com.example.demo01.mapper.MaterialsMapper;
import com.example.demo01.mapper.RestaurantsMapper;
import com.example.demo01.mapper.SystemConfigMapper;
import com.example.demo01.pojo.MaterialRecords;
import com.example.demo01.pojo.Materials;
import com.example.demo01.pojo.SystemConfig;
import com.entity.canteen.Restaurants;
import com.example.demo01.service.InventoryService;
import com.example.demo01.util.ExcelUtils;
import com.example.demo01.util.UserContext;
import com.result.Result;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private final MaterialsMapper materialsMapper;
    @Autowired
    private final MaterialRecordsMapper materialRecordsMapper;
    @Autowired
    private final RestaurantsMapper restaurantsMapper;
    @Autowired
    private final ExcelUtils excelUtils;
    @Autowired
    private final SystemConfigMapper systemConfigMapper;
    
    // 系统配置 - 库存预警阈值比例默认值
    private static final Map<String, Double> DEFAULT_ALERT_SETTINGS = Map.of(
            "warning", 0.7, // 库存低于阈值的70%时警告
            "danger", 0.3   // 库存低于阈值的30%时危险
    );
    
    // 库存预警设置的类型名称
    private static final String ALERT_SETTINGS_CATEGORY = "inventory_alert";
    
    // 物料分类定义
    private static final List<DictionaryItemDTO> MATERIAL_TYPES = Arrays.asList(
        new DictionaryItemDTO("vegetable", "蔬菜", "success"),
        new DictionaryItemDTO("meat", "肉类", "danger"),
        new DictionaryItemDTO("seasoning", "调味料", "warning"),
        new DictionaryItemDTO("staple", "主食", "info")
    );
    
    // 库存状态定义
    private static final List<DictionaryItemDTO> STATUS_OPTIONS = Arrays.asList(
        new DictionaryItemDTO("sufficient", "充足", "success"),
        new DictionaryItemDTO("warning", "预警", "warning"),
        new DictionaryItemDTO("insufficient", "不足", "danger")
    );

    @Override
    public Result getInventoryList(Integer page, Integer limit, String name, String category, String status, Long restaurantId) {
        try {
            // 设置分页参数，默认值
            if (page == null || page < 1) page = 1;
            if (limit == null || limit < 1) limit = 10;
            
            // 构建查询条件
            LambdaQueryWrapper<Materials> wrapper = new LambdaQueryWrapper<>();
            
            // 添加搜索条件
            if (name != null && !name.trim().isEmpty()) {
                wrapper.like(Materials::getName, name.trim());
            }
            if (category != null && !category.trim().isEmpty()) {
                wrapper.eq(Materials::getCategory, category.trim());
            }
            if (restaurantId != null) {
                wrapper.eq(Materials::getRestaurantId, restaurantId);
            }
            if (status != null && !status.trim().isEmpty()) {
                // status是计算出来的，这里暂时忽略，后续可以通过库存阈值过滤
            }
            
            // 按更新时间倒序排列
            wrapper.orderByDesc(Materials::getUpdatedAt);
            
            // 手动计算总数
            Long total = materialsMapper.selectCount(wrapper);
            
            // 计算偏移量
            long offset = (long) (page - 1) * limit;
            
            // 添加分页条件
            wrapper.last("LIMIT " + limit + " OFFSET " + offset);
            
            // 查询当前页数据
            List<Materials> materialsList = materialsMapper.selectList(wrapper);
            
            // 转换为DTO列表
            List<InventoryDTO> inventoryDTOList = materialsList.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
            // 计算总页数
            long pages = (total + limit - 1) / limit;
            
            // 构建返回结果
        Map<String, Object> data = new HashMap<>();
            data.put("items", inventoryDTOList);
            data.put("total", total);  // 使用手动计算的总数
            data.put("page", page);
            data.put("limit", limit);
            data.put("pages", pages);
        
        return Result.success(data);
            
        } catch (Exception e) {
            log.error("获取库存列表失败", e);
            return Result.error("获取库存列表失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result addInventory(InventoryDTO inventoryDTO) {
        Materials material = new Materials();
        BeanUtils.copyProperties(inventoryDTO, material);
        
        // 设置创建和更新时间
        LocalDateTime now = LocalDateTime.now();
        material.setCreatedAt(now);
        material.setUpdatedAt(now);
        
        // 确保状态有值
        if (material.getStatus() == null || material.getStatus().isEmpty()) {
            material.setStatus("active");
        }
        
        materialsMapper.insert(material);
        
        // 创建初始入库记录
        createMaterialRecord(material.getId(), "in", material.getCurrentStock(), 0.0, 
                material.getCurrentStock(), "初始化库存", null);
        
        return Result.success("添加物料成功");
    }

    @Override
    @Transactional
    public Result updateInventory(InventoryDTO inventoryDTO) {
        Materials existingMaterial = materialsMapper.selectById(inventoryDTO.getId());
        if (existingMaterial == null) {
            return Result.error("物料不存在");
        }
        
        Double originalStock = existingMaterial.getCurrentStock();
        Double newStock = inventoryDTO.getCurrentStock();
        
        // 检查库存是否有变化
        boolean stockChanged = !Objects.equals(originalStock, newStock);
        
        BeanUtils.copyProperties(inventoryDTO, existingMaterial);
        existingMaterial.setUpdatedAt(LocalDateTime.now());
        
        materialsMapper.updateById(existingMaterial);
        
        // 如果库存有变化，记录库存调整记录
        if (stockChanged) {
            String type = newStock > originalStock ? "adjust" : "adjust";
            Double quantity = Math.abs(newStock - originalStock);
            String reason = "库存调整: " + originalStock + " -> " + newStock;
            
            createMaterialRecord(existingMaterial.getId(), type, quantity, originalStock, 
                    newStock, reason, null);
        }
        
        return Result.success("更新物料成功");
    }

    @Override
    @Transactional
    public Result deleteInventory(Long id) {
        Materials material = materialsMapper.selectById(id);
        if (material == null) {
            return Result.error("物料不存在");
        }
        
        // 删除相关的操作记录
        LambdaQueryWrapper<MaterialRecords> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialRecords::getMaterialId, id);
        materialRecordsMapper.delete(wrapper);
        
        // 删除物料
        materialsMapper.deleteById(id);
        
        return Result.success("删除物料成功");
    }
    
    @Override
    @Transactional
    public Result batchDeleteInventory(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return Result.error("未选择要删除的物料");
        }
        
        // 检查所有ID是否有效
        List<Materials> materials = materialsMapper.selectByIds(Arrays.asList(ids));
        if (materials.size() != ids.length) {
            return Result.error("部分物料不存在");
        }
        
        try {
            // 删除相关的操作记录
            LambdaQueryWrapper<MaterialRecords> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(MaterialRecords::getMaterialId, (Object[]) ids);
            materialRecordsMapper.delete(wrapper);
            
            // 删除物料
            materialsMapper.deleteByIds(Arrays.asList(ids));
            
            return Result.success("批量删除成功，删除了" + ids.length + "个物料");
        } catch (Exception e) {
            log.error("批量删除物料失败", e);
            return Result.error("批量删除失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result restockInventory(Long id, RestockDTO restockDTO) {
        Materials material = materialsMapper.selectById(id);
        if (material == null) {
            return Result.error("物料不存在");
        }
        
        Double originalStock = material.getCurrentStock();
        Double newStock = originalStock + restockDTO.getQuantity();
        
        // 更新库存
        material.setCurrentStock(newStock);
        material.setUpdatedAt(LocalDateTime.now());
        materialsMapper.updateById(material);
        
        // 创建入库记录
        String reason = restockDTO.getReason() != null && !restockDTO.getReason().isBlank() 
                ? restockDTO.getReason() : "常规补货";
        
        createMaterialRecord(id, "in", restockDTO.getQuantity(), originalStock, newStock, 
                reason, restockDTO);
        
        return Result.success("补货成功");
    }

    @Override
    @Transactional
    public Result stockOutInventory(Long id, Double quantity, String remark) {
        Materials material = materialsMapper.selectById(id);
        if (material == null) {
            return Result.error("物料不存在");
        }
        
        Double originalStock = material.getCurrentStock();
        
        // 检查库存是否足够
        if (originalStock < quantity) {
            return Result.success("库存不足");
        }
        
        Double newStock = originalStock - quantity;
        
        // 更新库存
        material.setCurrentStock(newStock);
        material.setUpdatedAt(LocalDateTime.now());
        materialsMapper.updateById(material);
        
        // 创建出库记录
        String finalRemark = remark != null && !remark.isBlank() ? remark : "常规出库";
        createMaterialRecord(id, "out", quantity, originalStock, newStock, finalRemark, null);
        
        return Result.success("出库成功");
    }

    @Override
    @Transactional
    public Result importInventory(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !(originalFilename.endsWith(".xlsx") || originalFilename.endsWith(".xls"))) {
            return Result.error("只支持Excel文件(.xlsx或.xls)");
        }
        
        try {
            List<Materials> materialsList = excelUtils.parseExcelToMaterials(file.getInputStream());
            if (materialsList.isEmpty()) {
                return Result.error("导入的数据为空");
            }
            
            LocalDateTime now = LocalDateTime.now();
            for (Materials material : materialsList) {
                material.setCreatedAt(now);
                material.setUpdatedAt(now);
                
                // 确保code字段不为空且唯一
                if (material.getCode() == null || material.getCode().trim().isEmpty()) {
                    material.setCode(generateUniqueCode(material.getName(), material.getCategory()));
                } else {
                    // 检查code是否已存在，如果存在则生成新的
                    material.setCode(ensureUniqueCode(material.getCode(), material.getName(), material.getCategory()));
                }
                
                // 先检查是否已存在相同名称的物料
                LambdaQueryWrapper<Materials> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(Materials::getName, material.getName());
                Materials existingMaterial = materialsMapper.selectOne(queryWrapper);
                
                if (existingMaterial != null) {
                    // 更新已有物料
                    Double originalStock = existingMaterial.getCurrentStock();
                    Double newStock = material.getCurrentStock();
                    
                    existingMaterial.setCurrentStock(newStock);
                    existingMaterial.setCategory(material.getCategory());
                    existingMaterial.setUnit(material.getUnit());
                    existingMaterial.setMinStock(material.getMinStock());
                    existingMaterial.setUpdatedAt(now);
                    
                    materialsMapper.updateById(existingMaterial);
                    
                    // 记录库存变更
                    if (!Objects.equals(originalStock, newStock)) {
                        String type = newStock > originalStock ? "in" : "out";
                        Double quantity = Math.abs(newStock - originalStock);
                        createMaterialRecord(existingMaterial.getId(), type, quantity, originalStock, 
                                newStock, "批量导入调整", null);
                    }
                } else {
                    // 新增物料
                    materialsMapper.insert(material);
                    
                    // 创建初始库存记录
                    createMaterialRecord(material.getId(), "in", material.getCurrentStock(), 0.0, 
                            material.getCurrentStock(), "批量导入初始化", null);
                }
            }
            
            return Result.success("成功导入 " + materialsList.size() + " 条数据");
        } catch (Exception e) {
            log.error("导入物料数据失败", e);
            return Result.error("导入失败: " + e.getMessage());
        }
    }

    @Override
    public Resource exportInventory(Boolean all, String name, String category, String status) {
        List<Materials> materialsList;
        
        if (Boolean.TRUE.equals(all)) {
            // 导出全部数据
            materialsList = materialsMapper.selectList(new LambdaQueryWrapper<>());
        } else {
            // 导出筛选数据
            materialsList = materialsMapper.selectMaterialsForExport(name, category, status);
        }
        
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Workbook workbook = createInventoryExcel(materialsList);
            workbook.write(out);
            workbook.close();
            
            return new ByteArrayResource(out.toByteArray());
        } catch (IOException e) {
            log.error("导出物料数据失败", e);
            throw new RuntimeException("导出物料数据失败", e);
        }
    }

    @Override
    public Result getInventoryRecords(Long id, Integer page, Integer limit) {
        // 先检查物料是否存在
        Materials material = materialsMapper.selectById(id);
        if (material == null) {
            return Result.error("物料不存在");
        }
        
        Page<MaterialRecords> pageParam = new Page<>(page, limit);
        IPage<MaterialRecords> pageResult = materialRecordsMapper.selectRecordsByMaterialId(pageParam, id);
        
        Map<String, Object> data = new HashMap<>();
        data.put("total", pageResult.getTotal());
        data.put("items", pageResult.getRecords());
        data.put("material", convertToDTO(material));
        
        return Result.success(data);
    }

    @Override
    public Result getAlertSettings() {
        // 从数据库读取预警设置
        Map<String, Double> settings = loadAlertSettingsFromDb();
        return Result.success(settings);
    }

    @Override
    @Transactional
    public Result updateAlertSettings(Map<String, Object> settings) {
        try {
            LocalDateTime now = LocalDateTime.now();
            
            // 更新预警设置到数据库
            if (settings.containsKey("warning")) {
                saveAlertSetting("warning", Double.parseDouble(settings.get("warning").toString()), 
                        "库存低于阈值的警告百分比", now);
            }
            
            if (settings.containsKey("danger")) {
                saveAlertSetting("danger", Double.parseDouble(settings.get("danger").toString()),
                        "库存低于阈值的危险百分比", now);
            }
            
            return Result.success("更新预警设置成功");
        } catch (Exception e) {
            log.error("更新预警设置失败", e);
            return Result.error("更新预警设置失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result getMaterialTypes() {
        return Result.success(MATERIAL_TYPES);
    }
    
    @Override
    public Result getStatusOptions() {
        return Result.success(STATUS_OPTIONS);
    }

    @Override
    public Result getRestaurantList() {
        try {
            // 查询所有正常营业的餐厅
            LambdaQueryWrapper<Restaurants> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Restaurants::getStatus, "open")
                   .orderByAsc(Restaurants::getSort)
                   .orderByAsc(Restaurants::getId);
            
            List<Restaurants> restaurants = restaurantsMapper.selectList(wrapper);
            
            return Result.success(restaurants);
        } catch (Exception e) {
            log.error("获取餐厅列表失败", e);
            return Result.error("获取餐厅列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建物料操作记录
     */
    private void createMaterialRecord(Long materialId, String type, Double quantity, 
                                     Double stockBefore, Double stockAfter, String reason, 
                                     RestockDTO restockDTO) {
        MaterialRecords record = new MaterialRecords();
        record.setMaterialId(materialId);
        record.setType(type);
        record.setQuantity(quantity);
        record.setStockBefore(stockBefore);
        record.setStockAfter(stockAfter);
        record.setReason(reason);
        
        // 如果有补货数据，则设置相关字段
        if (restockDTO != null) {
            record.setUnitPrice(restockDTO.getUnitPrice());
            record.setTotalAmount(restockDTO.getTotalAmount());
            record.setRestaurantId(restockDTO.getRestaurantId());
            record.setRelatedType(restockDTO.getRelatedType());
            record.setRelatedId(restockDTO.getRelatedId());
            record.setRemark(restockDTO.getRemark());
        }
        
        // 从用户上下文获取操作员ID，如果不可用则使用默认值
        Long operatorId = UserContext.getCurrentUserId();
        record.setOperatorId(operatorId != null ? operatorId : 1L); // 默认为系统管理员
        
        record.setCreatedAt(LocalDateTime.now());
        
        materialRecordsMapper.insert(record);
    }
    
    /**
     * 将实体对象转换为DTO
     */
    private InventoryDTO convertToDTO(Materials material) {
        InventoryDTO dto = new InventoryDTO();
        BeanUtils.copyProperties(material, dto);
        dto.setUpdateTime(material.getUpdatedAt());
        
        // 计算当前库存状态
        String inventoryStatus;
        if (material.getCurrentStock() <= material.getMinStock() * 0.3) {
            inventoryStatus = "insufficient";
        } else if (material.getCurrentStock() <= material.getMinStock() * 0.7) {
            inventoryStatus = "warning";
        } else {
            inventoryStatus = "sufficient";
        }
        
        // 直接设置前端需要的兼容字段
        dto.setType(material.getCategory());  // 复制category到type
        dto.setStock(material.getCurrentStock());  // 复制currentStock到stock  
        dto.setThreshold(material.getMinStock());  // 复制minStock到threshold
        dto.setStatus(inventoryStatus);  // 设置计算后的库存状态
        
        return dto;
    }
    
    /**
     * 创建导出的Excel工作簿
     */
    private Workbook createInventoryExcel(List<Materials> materialsList) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("库存物料");
        
        // 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        
        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"物料ID", "物料名称", "物料编码", "物料分类", "库存数量", "单位", "最小库存", "最大库存", "单价", "供应商", "状态", "更新时间"};
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 15 * 256); // 设置列宽
        }
        
        // 填充数据
        int rowNum = 1;
        for (Materials material : materialsList) {
            Row row = sheet.createRow(rowNum++);
            
            row.createCell(0).setCellValue(material.getId());
            row.createCell(1).setCellValue(material.getName());
            row.createCell(2).setCellValue(material.getCode() != null ? material.getCode() : "");
            row.createCell(3).setCellValue(material.getCategory());
            row.createCell(4).setCellValue(material.getCurrentStock());
            row.createCell(5).setCellValue(material.getUnit());
            row.createCell(6).setCellValue(material.getMinStock());
            row.createCell(7).setCellValue(material.getMaxStock() != null ? material.getMaxStock() : 0.0);
            row.createCell(8).setCellValue(material.getUnitPrice() != null ? material.getUnitPrice() : 0.0);
            row.createCell(9).setCellValue(material.getSupplier() != null ? material.getSupplier() : "");
            row.createCell(10).setCellValue(material.getStatus());
            row.createCell(11).setCellValue(material.getUpdatedAt() != null ? 
                    material.getUpdatedAt().toString() : "");
        }
        
        return workbook;
    }
    
    /**
     * 从数据库加载库存预警设置
     */
    private Map<String, Double> loadAlertSettingsFromDb() {
        try {
            Map<String, Double> settings = new HashMap<>();
            
            List<SystemConfig> configs = systemConfigMapper.selectList(
                new LambdaQueryWrapper<SystemConfig>()
                    .eq(SystemConfig::getCategory, ALERT_SETTINGS_CATEGORY)
            );
            
            if (configs.isEmpty()) {
                // 如果数据库中没有配置，使用默认值并初始化到数据库
                initializeDefaultAlertSettings();
                return DEFAULT_ALERT_SETTINGS;
            }
            
            for (SystemConfig config : configs) {
                try {
                    settings.put(config.getKey(), Double.parseDouble(config.getValue()));
                } catch (NumberFormatException e) {
                    log.warn("库存预警设置值格式错误: {}={}", config.getKey(), config.getValue());
                }
            }
            
            // 如果某些设置缺失，用默认值补充
            DEFAULT_ALERT_SETTINGS.forEach(settings::putIfAbsent);
            
            return settings;
        } catch (Exception e) {
            log.error("加载库存预警设置失败，使用默认设置", e);
            return DEFAULT_ALERT_SETTINGS;
        }
    }
    
    /**
     * 初始化默认库存预警设置
     */
    private void initializeDefaultAlertSettings() {
        LocalDateTime now = LocalDateTime.now();
        DEFAULT_ALERT_SETTINGS.forEach((key, value) -> {
            saveAlertSetting(key, value, "库存预警阈值-" + key, now);
        });
    }
    
    /**
     * 保存单个库存预警设置
     */
    private void saveAlertSetting(String key, Double value, String description, LocalDateTime now) {
        SystemConfig config = new SystemConfig();
        config.setCategory(ALERT_SETTINGS_CATEGORY);
        config.setKey(key);
        config.setValue(value.toString());
        config.setDescription(description);
        config.setType("number");
        config.setIsPublic(false);
        config.setCreatedAt(now);
        config.setUpdatedAt(now);
        
        // 使用 insertOrUpdate 或先查询再决定插入还是更新
        LambdaQueryWrapper<SystemConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SystemConfig::getCategory, ALERT_SETTINGS_CATEGORY)
                   .eq(SystemConfig::getKey, key);
        
        SystemConfig existingConfig = systemConfigMapper.selectOne(queryWrapper);
        if (existingConfig != null) {
            existingConfig.setValue(value.toString());
            existingConfig.setUpdatedAt(now);
            systemConfigMapper.updateById(existingConfig);
        } else {
            systemConfigMapper.insert(config);
        }
    }

    /**
     * 生成唯一的物料编码
     * 规则：类别前缀 + 物料名称首字母 + 随机数字
     */
    private String generateUniqueCode(String materialName, String category) {
        String prefix = getCategoryPrefix(category);
        String namePrefix = getNamePrefix(materialName);
        
        // 最多尝试10次生成唯一code
        for (int i = 0; i < 10; i++) {
            String code = prefix + namePrefix + String.format("%03d", (int)(Math.random() * 1000));
            
            // 检查code是否已存在
            LambdaQueryWrapper<Materials> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Materials::getCode, code);
            Materials existing = materialsMapper.selectOne(queryWrapper);
            
            if (existing == null) {
                return code;
            }
        }
        
        // 如果10次都重复，使用时间戳作为后缀
        long timestamp = System.currentTimeMillis() % 10000;
        return prefix + namePrefix + String.format("%04d", timestamp);
    }
    
    /**
     * 确保编码唯一性，如果已存在则生成新的
     */
    private String ensureUniqueCode(String originalCode, String materialName, String category) {
        // 检查原始code是否已存在
        LambdaQueryWrapper<Materials> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Materials::getCode, originalCode);
        Materials existing = materialsMapper.selectOne(queryWrapper);
        
        if (existing == null) {
            return originalCode; // 原始code唯一，直接使用
        }
        
        // 如果已存在，生成新的唯一code
        return generateUniqueCode(materialName, category);
    }
    
    /**
     * 根据物料类别获取编码前缀
     */
    private String getCategoryPrefix(String category) {
        switch (category.toLowerCase()) {
            case "vegetable": return "VEG";
            case "meat": return "MEA";
            case "seasoning": return "SEA";
            case "staple": return "STA";
            default: return "MAT";
        }
    }
    
    /**
     * 从物料名称提取前缀（取首字母或拼音首字母）
     */
    private String getNamePrefix(String materialName) {
        if (materialName == null || materialName.trim().isEmpty()) {
            return "XX";
        }
        
        materialName = materialName.trim();
        
        // 如果是英文，取前两个字母
        if (materialName.matches("^[a-zA-Z].*")) {
            return materialName.substring(0, Math.min(2, materialName.length())).toUpperCase();
        }
        
        // 如果是中文，简单映射常见物料名称
        Map<String, String> chineseMapping = new HashMap<>();
        chineseMapping.put("猪肉", "ZR");
        chineseMapping.put("牛肉", "NR");
        chineseMapping.put("鸡肉", "JR");
        chineseMapping.put("鱼肉", "YR");
        chineseMapping.put("土豆", "TD");
        chineseMapping.put("胡萝卜", "HL");
        chineseMapping.put("白菜", "BC");
        chineseMapping.put("大米", "DM");
        chineseMapping.put("面粉", "MF");
        chineseMapping.put("食用油", "SY");
        chineseMapping.put("盐", "YA");
        chineseMapping.put("糖", "TA");
        
        return chineseMapping.getOrDefault(materialName, "XX");
    }

    @Override
    public void downloadTemplate(HttpServletResponse response) {
        try {
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("库存物料导入模板");
            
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
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"物料名称*", "物料类型*", "当前库存*", "单位*", "预警阈值*", "备注"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 15 * 256); // 设置列宽
            }
            
            // 添加说明行
            Row noteRow = sheet.createRow(1);
            Cell noteCell = noteRow.createCell(0);
            noteCell.setCellValue("说明：带*号的为必填项");
            noteCell.setCellStyle(noteStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(1, 1, 0, headers.length - 1));
            
            // 添加示例数据行
            Row exampleRow = sheet.createRow(2);
            String[] examples = {"土豆", "vegetable", "100", "斤", "50", "新鲜蔬菜"};
            for (int i = 0; i < examples.length; i++) {
                Cell cell = exampleRow.createCell(i);
                cell.setCellValue(examples[i]);
            }
            
            // 添加第二行示例
            Row example2Row = sheet.createRow(3);
            String[] examples2 = {"猪肉", "meat", "30", "斤", "20", "冷冻肉类"};
            for (int i = 0; i < examples2.length; i++) {
                Cell cell = example2Row.createCell(i);
                cell.setCellValue(examples2[i]);
            }
            
            // 添加类型说明
            Row typeNoteRow = sheet.createRow(5);
            Cell typeNoteCell = typeNoteRow.createCell(0);
            typeNoteCell.setCellValue("物料类型说明：vegetable(蔬菜), meat(肉类), seasoning(调味料), staple(主食)");
            typeNoteCell.setCellStyle(noteStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(5, 5, 0, headers.length - 1));
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=inventory_import_template.xlsx");
            
            // 写入响应
            workbook.write(response.getOutputStream());
            workbook.close();
            
        } catch (Exception e) {
            log.error("下载库存导入模板失败", e);
            throw new RuntimeException("下载模板失败: " + e.getMessage(), e);
        }
    }
} 