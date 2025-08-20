package com.example.demo01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo01.dto.StaffQueryDTO;
import com.example.demo01.dto.StaffCreateDTO;
import com.example.demo01.dto.StaffUpdateDTO;
import com.entity.user.WindowStaffUsers;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 员工管理服务接口
 * 
 * @author Admin
 * @since 2024-12-19
 */
public interface StaffService extends IService<WindowStaffUsers> {

    /**
     * 分页查询员工列表
     * 
     * @param queryDTO 查询条件
     * @return 员工分页数据
     */
    IPage<WindowStaffUsers> getStaffPage(StaffQueryDTO queryDTO);

    /**
     * 分页查询员工列表（包含关联信息）
     * 
     * @param queryDTO 查询条件
     * @return 员工分页数据（包含餐厅名、窗口名、楼层名等关联信息）
     */
    IPage<Map<String, Object>> getStaffPageWithDetails(StaffQueryDTO queryDTO);

    /**
     * 手动分页查询员工列表（包含关联信息）
     * 禁用自动count查询，手动执行count统计
     * 
     * @param queryDTO 查询条件
     * @return 员工分页数据（包含餐厅名、窗口名、楼层名等关联信息）
     */
    IPage<Map<String, Object>> getStaffPageWithDetailsManual(StaffQueryDTO queryDTO);

    /**
     * 获取员工详情
     * 
     * @param id 员工ID
     * @return 员工详情
     */
    WindowStaffUsers getStaffDetail(Long id);

    /**
     * 创建员工
     * 
     * @param createDTO 员工创建数据
     * @return 创建的员工信息
     */
    WindowStaffUsers createStaff(StaffCreateDTO createDTO);

    /**
     * 更新员工信息
     * 
     * @param id 员工ID
     * @param updateDTO 员工更新数据
     * @return 更新后的员工信息
     */
    WindowStaffUsers updateStaff(Long id, StaffUpdateDTO updateDTO);

    /**
     * 删除员工（软删除）
     * 
     * @param id 员工ID
     * @return 是否删除成功
     */
    boolean deleteStaff(Long id);

    /**
     * 批量删除员工
     * 
     * @param ids 员工ID列表
     * @return 删除的员工数量
     */
    int batchDeleteStaff(List<Long> ids);

    /**
     * 更新员工状态
     * 
     * @param id 员工ID
     * @param status 状态(0:禁用,1:启用)
     * @return 是否更新成功
     */
    boolean updateStaffStatus(Long id, Integer status);

    /**
     * 重置员工密码
     * 
     * @param id 员工ID
     * @return 新密码
     */
    String resetPassword(Long id);

    /**
     * 获取员工角色列表
     * 
     * @return 角色列表
     */
    List<Map<String, Object>> getStaffRoles();

    /**
     * 获取部门列表
     * 
     * @return 部门列表
     */
    List<Map<String, Object>> getStaffDepartments();



    /**
     * 导出员工数据
     * 
     * @param queryDTO 查询条件
     * @param response HTTP响应
     */
    void exportStaff(StaffQueryDTO queryDTO, HttpServletResponse response);

    /**
     * 下载导入模板
     * 
     * @param response HTTP响应
     */
    void downloadTemplate(HttpServletResponse response);

    /**
     * 批量导入员工
     * 
     * @param file Excel文件
     * @return 导入结果
     */
    Map<String, Object> batchImport(MultipartFile file);
} 