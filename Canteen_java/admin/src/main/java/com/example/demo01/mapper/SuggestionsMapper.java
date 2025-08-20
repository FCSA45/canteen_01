package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo01.pojo.Suggestions;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 建议数据访问层
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Mapper
public interface SuggestionsMapper extends BaseMapper<Suggestions> {

    /**
     * 分页查询建议列表（包含用户和餐厅信息）
     * @param page 分页参数
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Suggestions> selectSuggestionsPage(Page<Suggestions> page, @Param("params") Map<String, Object> params);

    /**
     * 根据ID查询建议详情（包含关联信息）
     * @param id 建议ID
     * @return 建议详情
     */
    Suggestions selectSuggestionDetail(@Param("id") Long id);

    /**
     * 根据用户ID查询建议列表
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> selectByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 根据餐厅ID查询建议列表
     * @param restaurantId 餐厅ID
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> selectByRestaurantId(@Param("restaurantId") Long restaurantId, @Param("limit") Integer limit);

    /**
     * 根据状态查询建议列表
     * @param status 状态
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> selectByStatus(@Param("status") String status, @Param("limit") Integer limit);

    /**
     * 根据类型查询建议列表
     * @param type 类型
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> selectByType(@Param("type") String type, @Param("limit") Integer limit);

    /**
     * 根据优先级查询建议列表
     * @param priority 优先级
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> selectByPriority(@Param("priority") Integer priority, @Param("limit") Integer limit);

    /**
     * 更新建议状态
     * @param id 建议ID
     * @param status 新状态
     * @param adminReply 管理员回复
     * @param repliedBy 回复人ID
     * @param repliedAt 回复时间
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer updateSuggestionStatus(@Param("id") Long id,
                                  @Param("status") String status,
                                  @Param("adminReply") String adminReply,
                                  @Param("repliedBy") Long repliedBy,
                                  @Param("repliedAt") LocalDateTime repliedAt,
                                  @Param("updateTime") LocalDateTime updateTime);

    /**
     * 批量更新建议状态
     * @param ids ID列表
     * @param status 状态
     * @param repliedBy 回复人ID
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer batchUpdateStatus(@Param("ids") List<Long> ids,
                             @Param("status") String status,
                             @Param("repliedBy") Long repliedBy,
                             @Param("updateTime") LocalDateTime updateTime);

    /**
     * 更新建议优先级
     * @param id 建议ID
     * @param priority 优先级
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer updatePriority(@Param("id") Long id,
                          @Param("priority") Integer priority,
                          @Param("updateTime") LocalDateTime updateTime);

    /**
     * 查询建议统计信息
     * @param params 查询参数
     * @return 统计数据
     */
    Map<String, Object> selectSuggestionStatistics(@Param("params") Map<String, Object> params);

    /**
     * 按状态统计建议数量
     * @return 状态统计
     */
    List<Map<String, Object>> countByStatus();

    /**
     * 按类型统计建议数量
     * @return 类型统计
     */
    List<Map<String, Object>> countByType();

    /**
     * 按优先级统计建议数量
     * @return 优先级统计
     */
    List<Map<String, Object>> countByPriority();

    /**
     * 按餐厅统计建议数量
     * @param limit 限制数量
     * @return 餐厅统计
     */
    List<Map<String, Object>> countByRestaurant(@Param("limit") Integer limit);

    /**
     * 查询待处理建议数量
     * @return 待处理数量
     */
    Long countPendingSuggestions();

    /**
     * 查询今日新增建议数量
     * @param date 日期
     * @return 今日新增数量
     */
    Long countTodayAdded(@Param("date") String date);

    /**
     * 查询建议处理时效统计
     * @param params 查询参数
     * @return 时效统计
     */
    Map<String, Object> selectProcessingTimeStats(@Param("params") Map<String, Object> params);

    /**
     * 根据关键词搜索建议
     * @param keyword 关键词
     * @param limit 限制数量
     * @return 建议列表
     */
    List<Suggestions> searchByKeyword(@Param("keyword") String keyword, @Param("limit") Integer limit);

    /**
     * 查询用户满意度统计
     * @param params 查询参数
     * @return 满意度统计
     */
    Map<String, Object> selectSatisfactionStats(@Param("params") Map<String, Object> params);

    /**
     * 查询建议趋势数据
     * @param params 查询参数
     * @return 趋势数据
     */
    List<Map<String, Object>> selectSuggestionTrends(@Param("params") Map<String, Object> params);

    /**
     * 查询热门建议类型
     * @param limit 限制数量
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 热门类型
     */
    List<Map<String, Object>> selectPopularTypes(@Param("limit") Integer limit,
                                                @Param("dateStart") String dateStart,
                                                @Param("dateEnd") String dateEnd);

    /**
     * 软删除建议
     * @param ids ID列表
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer softDeleteByIds(@Param("ids") List<Long> ids, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 恢复软删除的建议
     * @param ids ID列表
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer restoreByIds(@Param("ids") List<Long> ids, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 检查用户是否可以提交建议（防止频繁提交）
     * @param userId 用户ID
     * @param minutes 时间间隔（分钟）
     * @return 是否可以提交
     */
    Boolean canUserSubmitSuggestion(@Param("userId") Long userId, @Param("minutes") Integer minutes);

    /**
     * 查询用于导出的建议数据
     * @param params 查询参数
     * @return 建议列表
     */
    List<Suggestions> selectExportSuggestions(@Param("params") Map<String, Object> params);
} 