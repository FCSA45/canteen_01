package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo01.pojo.ReviewReply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 评价回复Mapper接口
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Mapper
public interface ReviewReplyMapper extends BaseMapper<ReviewReply> {

    // ==================== 基础查询功能 ====================

    /**
     * 根据评价ID查询回复列表
     * @param reviewId 评价ID
     * @return 回复列表（包含用户信息）
     */
    List<Map<String, Object>> selectByReviewId(@Param("reviewId") Long reviewId);

    /**
     * 分页查询回复列表
     * @param page 分页参数
     * @param params 查询参数
     * @return 分页结果
     */
    IPage<Map<String, Object>> selectRepliesPage(Page<Map<String, Object>> page, 
                                                 @Param("params") Map<String, Object> params);

    /**
     * 根据ID查询回复详情
     * @param id 回复ID
     * @return 回复详情（包含关联信息）
     */
    Map<String, Object> selectReplyDetail(@Param("id") Long id);

    // ==================== 状态管理 ====================

    /**
     * 批量更新回复状态
     * @param ids 回复ID列表
     * @param status 状态
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer batchUpdateStatus(@Param("ids") List<Long> ids, 
                             @Param("status") String status, 
                             @Param("updateTime") LocalDateTime updateTime);

    /**
     * 软删除回复
     * @param ids 回复ID列表
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer softDeleteByIds(@Param("ids") List<Long> ids, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 隐藏回复
     * @param ids 回复ID列表
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer hideByIds(@Param("ids") List<Long> ids, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 恢复回复
     * @param ids 回复ID列表
     * @param updateTime 更新时间
     * @return 影响行数
     */
    Integer restoreByIds(@Param("ids") List<Long> ids, @Param("updateTime") LocalDateTime updateTime);

    // ==================== 统计查询 ====================

    /**
     * 根据评价ID统计回复数量
     * @param reviewId 评价ID
     * @return 回复数量
     */
    Long countByReviewId(@Param("reviewId") Long reviewId);

    /**
     * 根据用户查询回复列表
     * @param userId 用户ID
     * @param userType 用户类型
     * @param limit 限制数量
     * @return 回复列表
     */
    List<ReviewReply> selectByUserId(@Param("userId") Long userId, 
                                    @Param("userType") String userType, 
                                    @Param("limit") Integer limit);

    /**
     * 查询子回复列表
     * @param parentId 父回复ID
     * @return 子回复列表
     */
    List<Map<String, Object>> selectChildReplies(@Param("parentId") Long parentId);

    /**
     * 查询回复统计信息
     * @param params 查询参数
     * @return 统计信息
     */
    Map<String, Object> selectReplyStatistics(@Param("params") Map<String, Object> params);

    /**
     * 根据关键词搜索回复
     * @param keyword 关键词
     * @param limit 限制数量
     * @return 回复列表
     */
    List<Map<String, Object>> searchByKeyword(@Param("keyword") String keyword, 
                                             @Param("limit") Integer limit);

    /**
     * 检查回复是否存在
     * @param replyId 回复ID
     * @return 是否存在
     */
    Boolean checkReplyExists(@Param("replyId") Long replyId);

    /**
     * 查询今日新增回复数量
     * @param date 日期
     * @return 数量
     */
    Long countTodayAdded(@Param("date") String date);

    /**
     * 查询热门回复用户
     * @param params 查询参数
     * @param limit 限制数量
     * @return 用户列表
     */
    List<Map<String, Object>> selectActiveReplyUsers(@Param("params") Map<String, Object> params, 
                                                     @Param("limit") Integer limit);
} 