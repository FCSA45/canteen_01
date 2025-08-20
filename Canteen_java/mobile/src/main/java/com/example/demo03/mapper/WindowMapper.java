package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.Window;
import com.example.demo03.dto.WindowBalanceStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 窗口数据访问接口
 */
@Mapper
public interface WindowMapper extends BaseMapper<Window> {
    
    /**
     * 根据餐厅ID查询窗口列表
     * @param restaurantId 餐厅ID
     * @return 窗口列表
     */
    @Select("SELECT * FROM windows WHERE restaurant_id = #{restaurantId} AND deleted_at IS NULL ORDER BY sort ASC, id ASC")
    List<Window> findByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    /**
     * 根据状态查询窗口列表
     * @param status 窗口状态
     * @return 窗口列表
     */
    @Select("SELECT * FROM windows WHERE status = #{status} AND deleted_at IS NULL ORDER BY sort ASC, id ASC")
    List<Window> findByStatus(@Param("status") String status);
    
    /**
     * 更新窗口图片
     * @param id 窗口ID
     * @param imageUrl 图片URL
     * @return 影响行数
     */
    @Update("UPDATE windows SET image = #{imageUrl}, updated_at = NOW() WHERE id = #{id}")
    int updateImage(@Param("id") Long id, @Param("imageUrl") String imageUrl);
    
    /**
     * 更新窗口状态
     * @param id 窗口ID
     * @param status 状态
     * @return 影响行数
     */
    @Update("UPDATE windows SET status = #{status}, updated_at = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);
    
    /**
     * 检查窗口编码是否存在
     * @param code 窗口编码
     * @param excludeId 排除的窗口ID（用于更新时检查）
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM windows WHERE code = #{code} AND deleted_at IS NULL " +
            "AND (#{excludeId} IS NULL OR id != #{excludeId})")
    int countByCode(@Param("code") String code, @Param("excludeId") Long excludeId);
    
    // ============= XML文件中定义的方法 =============
    
    /**
     * 窗口详情查询（包含餐厅信息）
     * @param windowId 窗口ID
     * @return 窗口详情
     */
    Map<String, Object> selectWindowDetail(@Param("windowId") Long windowId);
    
    /**
     * 查询窗口今日统计
     * @param windowId 窗口ID
     * @return 今日统计
     */
    Map<String, Object> selectWindowTodayStats(@Param("windowId") Long windowId);
    
    /**
     * 查询窗口订单状态统计
     * @param windowId 窗口ID
     * @return 状态统计
     */
    List<Map<String, Object>> selectWindowOrderStatusCount(@Param("windowId") Long windowId);
    
    /**
     * 更新窗口综合信息
     * @param id 窗口ID
     * @param name 窗口名称
     * @param windowType 窗口类型
     * @param position 位置
     * @param contactPhone 联系电话
     * @param operatingHours 营业时间
     * @param description 描述
     * @return 影响行数
     */
    int updateWindowComprehensive(@Param("id") Long id,
                                  @Param("name") String name,
                                  @Param("windowType") String windowType,
                                  @Param("position") String position,
                                  @Param("contactPhone") String contactPhone,
                                  @Param("operatingHours") String operatingHours,
                                  @Param("description") String description);
    
    /**
     * 查询餐厅楼层窗口列表
     * @param restaurantId 餐厅ID
     * @param floor 楼层
     * @return 窗口列表
     */
    List<Map<String, Object>> selectWindowsByRestaurantAndFloor(@Param("restaurantId") Long restaurantId, 
                                                                 @Param("floor") Integer floor);
    
    /**
     * 查询热门窗口列表
     * @param limit 限制数量
     * @return 热门窗口列表
     */
    List<Map<String, Object>> selectPopularWindows(@Param("limit") Integer limit);
    
    /**
     * 查询活跃窗口列表（有订单的窗口）
     * @return 活跃窗口列表
     */
    List<Map<String, Object>> selectActiveWindows();
    
    /**
     * 批量更新窗口状态
     * @param windowIds 窗口ID列表
     * @param status 状态
     * @return 影响行数
     */
    int batchUpdateWindowStatus(@Param("windowIds") List<Long> windowIds, @Param("status") String status);

    /**
     * 更新窗口图片
     * @param id 窗口ID
     * @param imageUrl 图片URL
     * @return 影响行数
     */
    int updateWindowImage(@Param("id") Long id, @Param("imageUrl") String imageUrl);

    /**
     * 根据窗口ID获取余额统计信息
     * @param windowId 窗口ID
     * @return 余额统计信息
     */
    WindowBalanceStats getBalanceStatsByWindowId(@Param("windowId") Long windowId);
    
    /**
     * 计算窗口今日收入
     * @param windowId 窗口ID
     * @return 今日收入
     */
    BigDecimal getTodayIncomeByWindowId(@Param("windowId") Long windowId);
    
    /**
     * 计算窗口本月收入
     * @param windowId 窗口ID
     * @return 本月收入
     */
    BigDecimal getMonthIncomeByWindowId(@Param("windowId") Long windowId);
    
    /**
     * 从window_statistics汇总表获取今日收入
     * @param windowId 窗口ID
     * @return 今日收入
     */
    BigDecimal getTodayIncomeFromStatistics(@Param("windowId") Long windowId);
    
    /**
     * 从window_statistics汇总表获取本月收入
     * @param windowId 窗口ID
     * @return 本月收入
     */
    BigDecimal getMonthIncomeFromStatistics(@Param("windowId") Long windowId);
    
    /**
     * 更新窗口基本信息
     * @param window 窗口信息
     * @return 影响行数
     */
    int updateWindowInfo(Window window);
    
    /**
     * 更新窗口余额统计（今日收入和本月收入）
     * @param windowId 窗口ID
     * @return 影响行数
     */
    int updateWindowBalanceStats(@Param("windowId") Long windowId);
    
    /**
     * 获取窗口完整信息（包含余额统计）
     * @param windowId 窗口ID
     * @return 窗口完整信息
     */
    Map<String, Object> getWindowFullInfo(@Param("windowId") Long windowId);
    
    // ============= 新增的汇总表查询方法 =============
    
    /**
     * 从window_statistics表获取收入趋势数据
     * @param windowId 窗口ID
     * @param days 天数
     * @return 收入趋势数据
     */
    List<Map<String, Object>> getIncomeTrendFromStatistics(@Param("windowId") Long windowId, 
                                                            @Param("days") Integer days);
    
    /**
     * 获取窗口在指定日期范围内的每日统计数据
     * @param windowId 窗口ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 每日统计数据列表
     */
    List<Map<String, Object>> getDailyStatsInRange(@Param("windowId") Long windowId,
                                                    @Param("startDate") String startDate,
                                                    @Param("endDate") String endDate);
} 