package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.entity.user.WindowStaffUsers;
import com.example.demo01.dto.StaffQueryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 员工管理Mapper接口
 * 复杂查询在XML文件中实现
 * 
 * @author Admin
 * @since 2024-12-19
 */
@Mapper
public interface StaffMapper extends BaseMapper<WindowStaffUsers> {

    /**
     * 分页查询员工列表（复杂查询）
     * 包含窗口名称、餐厅名称等关联信息
     * 
     * @param page 分页参数
     * @param queryDTO 查询条件
     * @return 员工分页数据
     */
    IPage<Map<String, Object>> selectStaffPageWithDetails(Page<WindowStaffUsers> page, @Param("query") StaffQueryDTO queryDTO);

    /**
     * 统计符合条件的员工总数（用于手动分页）
     * 
     * @param queryDTO 查询条件
     * @return 员工总数
     */
    Long countStaffWithDetails(@Param("query") StaffQueryDTO queryDTO);

    /**
     * 手动分页查询员工列表（用于getStaffPageWithDetailsManual方法）
     * 
     * @param query 查询条件
     * @param startIndex 开始索引
     * @param pageSize 每页记录数
     * @return 员工列表
     */
    List<Map<String, Object>> selectStaffListForManualPaging(@Param("query") StaffQueryDTO query, 
                                                         @Param("startIndex") long startIndex, 
                                                         @Param("pageSize") long pageSize);

    /**
     * 根据餐厅ID获取员工列表
     * 
     * @param restaurantId 餐厅ID
     * @return 员工列表
     */
    List<WindowStaffUsers> selectStaffByRestaurantId(@Param("restaurantId") Long restaurantId);

    /**
     * 根据窗口ID获取员工列表
     * 
     * @param windowId 窗口ID
     * @return 员工列表
     */
    List<WindowStaffUsers> selectStaffByWindowId(@Param("windowId") Long windowId);

    /**
     * 获取未分配窗口的员工列表
     * 
     * @param restaurantId 餐厅ID
     * @return 未分配员工列表
     */
    List<WindowStaffUsers> selectUnassignedStaff(@Param("restaurantId") Long restaurantId);

    /**
     * 根据条件统计员工数量
     * 
     * @param queryDTO 查询条件
     * @return 员工数量
     */
    Long countStaffByConditions(@Param("query") StaffQueryDTO queryDTO);

    /**
     * 获取员工工作统计信息
     * 
     * @param restaurantId 餐厅ID
     * @return 统计信息
     */
    Map<String, Object> selectStaffWorkStatistics(@Param("restaurantId") Long restaurantId);

    /**
     * 批量更新员工状态
     * 
     * @param ids 员工ID列表
     * @param status 目标状态
     * @return 更新的记录数
     */
    int batchUpdateStaffStatus(@Param("ids") List<Long> ids, @Param("status") Integer status);

    /**
     * 根据用户名查询员工
     * 
     * @param username 用户名
     * @return 员工信息
     */
    WindowStaffUsers selectByUsername(@Param("username") String username);

    /**
     * 根据工号查询员工
     * 
     * @param staffId 工号
     * @return 员工信息
     */
    WindowStaffUsers selectByStaffId(@Param("staffId") String staffId);

    /**
     * 根据手机号查询员工
     * 
     * @param phone 手机号
     * @return 员工信息
     */
    WindowStaffUsers selectByPhone(@Param("phone") String phone);

    /**
     * 获取员工详情（包含关联信息）
     * 
     * @param id 员工ID
     * @return 员工详情
     */
    Map<String, Object> selectStaffDetailById(@Param("id") Long id);

    /**
     * 搜索员工（关键词搜索）
     * 
     * @param keyword 关键词
     * @param restaurantId 餐厅ID（可选）
     * @param limit 限制数量
     * @return 员工列表
     */
    List<Map<String, Object>> searchStaff(@Param("keyword") String keyword, 
                                         @Param("restaurantId") Long restaurantId, 
                                         @Param("limit") Integer limit);

    /**
     * 根据工号模式查询最大工号
     * 
     * @param codePattern 工号模式（如：CT01-2025-%）
     * @return 最大工号
     */
    String getMaxStaffCodeByPattern(@Param("codePattern") String codePattern);

    /**
     * 检查工号是否存在（排除指定ID）
     * 
     * @param staffId 工号
     * @param excludeId 排除的员工ID（可为null）
     * @return 是否存在
     */
    Boolean checkStaffIdExists(@Param("staffId") String staffId, @Param("excludeId") Long excludeId);

    /**
     * 根据窗口ID获取窗口信息（包含餐厅ID）
     * 
     * @param windowId 窗口ID
     * @return 窗口信息
     */
    Map<String, Object> selectWindowInfoById(@Param("windowId") Long windowId);

    /**
     * 执行动态SQL查询（用于楼层、窗口查找等）
     * 
     * @param sql SQL语句
     * @param params 参数数组
     * @return 查询结果
     */
    @Select("${sql}")
    List<Map<String, Object>> executeDynamicSql(@Param("sql") String sql, @Param("params") Object... params);
} 