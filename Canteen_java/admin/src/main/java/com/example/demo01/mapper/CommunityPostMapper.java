package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.entity.community.CommunityPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 社区帖子管理Mapper
 * 
 * @author System
 * @since 2025-01-21
 */
@Mapper
public interface CommunityPostMapper extends BaseMapper<CommunityPost> {
    
    /**
     * 分页查询帖子列表（包含用户信息）
     * @param page 分页参数
     * @param params 查询参数
     * @return 帖子列表
     */
    IPage<Map<String, Object>> selectPostsPageWithUser(@Param("page") Page<CommunityPost> page, 
                                                        @Param("params") Map<String, Object> params);
    
    /**
     * 查询帖子详情（包含用户信息）
     * @param postId 帖子ID
     * @return 帖子详情
     */
    Map<String, Object> selectPostDetailWithUser(@Param("postId") Long postId);
    
    /**
     * 根据用户ID查询帖子列表
     * @param page 分页参数
     * @param userId 用户ID
     * @return 帖子列表
     */
    IPage<Map<String, Object>> selectPostsByUserId(@Param("page") Page<CommunityPost> page, 
                                                    @Param("userId") Long userId);
    
    /**
     * 查询待审核帖子列表
     * @param page 分页参数
     * @param params 查询参数
     * @return 待审核帖子列表
     */
    IPage<Map<String, Object>> selectPendingPosts(@Param("page") Page<CommunityPost> page, 
                                                   @Param("params") Map<String, Object> params);
    
    /**
     * 统计帖子数量按状态
     * @return 统计结果
     */
    List<Map<String, Object>> countPostsByStatus();
    
    /**
     * 统计帖子数量按分类
     * @return 统计结果
     */
    List<Map<String, Object>> countPostsByCategory();
    
    /**
     * 查询热门帖子
     * @param limit 限制数量
     * @return 热门帖子列表
     */
    List<Map<String, Object>> selectHotPosts(@Param("limit") Integer limit);
    
    /**
     * 批量更新帖子状态
     * @param postIds 帖子ID列表
     * @param status 新状态
     * @param adminId 管理员ID
     * @return 更新数量
     */
    int batchUpdateStatus(@Param("postIds") List<Long> postIds, 
                         @Param("status") String status, 
                         @Param("adminId") Long adminId);
    
    /**
     * 批量更新审核状态
     * @param postIds 帖子ID列表
     * @param auditStatus 审核状态
     * @param auditReason 审核原因
     * @param adminId 管理员ID
     * @return 更新数量
     */
    int batchUpdateAuditStatus(@Param("postIds") List<Long> postIds,
                              @Param("auditStatus") String auditStatus,
                              @Param("auditReason") String auditReason,
                              @Param("adminId") Long adminId);
} 