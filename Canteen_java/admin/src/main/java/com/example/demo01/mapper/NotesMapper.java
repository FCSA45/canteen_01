package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.admin.AdminNote;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 便签数据访问层
 * 
 * @author Admin
 * @since 2024-12-20
 */
@Mapper
public interface NotesMapper extends BaseMapper<AdminNote> {

    /**
     * 根据用户ID获取便签列表
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 便签列表
     */
    List<AdminNote> selectByUserId(@Param("userId") Long userId, @Param("userType") String userType);

    /**
     * 获取用户的置顶便签
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 置顶便签列表
     */
    List<AdminNote> selectPinnedByUserId(@Param("userId") Long userId, @Param("userType") String userType);

    /**
     * 根据分类获取便签
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @param category 分类
     * @return 便签列表
     */
    List<AdminNote> selectByCategory(@Param("userId") Long userId, @Param("userType") String userType, @Param("category") String category);

    /**
     * 根据ID和用户ID获取便签详情
     * 
     * @param id 便签ID
     * @param userId 用户ID
     * @return 便签详情
     */
    AdminNote selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 更新便签状态
     * 
     * @param id 便签ID
     * @param status 状态
     * @param userId 用户ID
     * @return 更新行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("userId") Long userId);

    /**
     * 更新置顶状态
     * 
     * @param id 便签ID
     * @param isPinned 是否置顶
     * @param userId 用户ID
     * @return 更新行数
     */
    int updatePinned(@Param("id") Long id, @Param("isPinned") Boolean isPinned, @Param("userId") Long userId);

    /**
     * 更新查看信息
     * 
     * @param id 便签ID
     * @param userId 用户ID
     * @return 更新行数
     */
    int updateViewInfo(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 批量删除便签
     * 
     * @param ids 便签ID列表
     * @param userId 用户ID
     * @return 删除行数
     */
    int batchDelete(@Param("ids") List<Long> ids, @Param("userId") Long userId);

    /**
     * 获取需要提醒的便签
     * 
     * @return 需要提醒的便签列表
     */
    List<AdminNote> selectRemindNotes();

    /**
     * 标记提醒已处理
     * 
     * @param ids 便签ID列表
     * @return 更新行数
     */
    int markReminded(@Param("ids") List<Long> ids);

    /**
     * 获取用户便签统计信息
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 统计信息
     */
    Map<String, Object> getUserNoteStats(@Param("userId") Long userId, @Param("userType") String userType);

    /**
     * 搜索便签
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @param keyword 关键词
     * @param category 分类
     * @param priority 优先级
     * @param limit 限制数量
     * @return 便签列表
     */
    List<AdminNote> searchNotes(@Param("userId") Long userId, 
                               @Param("userType") String userType,
                               @Param("keyword") String keyword,
                               @Param("category") String category,
                               @Param("priority") Integer priority,
                               @Param("limit") Integer limit);

    /**
     * 清理过期的已删除便签
     * 
     * @param days 保留天数
     * @return 清理数量
     */
    int cleanupDeletedNotes(@Param("days") int days);

    /**
     * 获取可见的便签列表（过滤掉昨日及之前完成的便签）
     * 规则：显示当日新建的便签 + 历史未完成的便签
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 可见便签列表
     */
    List<AdminNote> selectVisibleNotes(@Param("userId") Long userId, @Param("userType") String userType);

    /**
     * 获取可见的置顶便签（过滤掉昨日及之前完成的便签）
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 可见置顶便签列表
     */
    List<AdminNote> selectVisiblePinnedNotes(@Param("userId") Long userId, @Param("userType") String userType);

    /**
     * 根据分类获取可见便签（过滤掉昨日及之前完成的便签）
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @param category 分类
     * @return 可见便签列表
     */
    List<AdminNote> selectVisibleNotesByCategory(@Param("userId") Long userId, @Param("userType") String userType, @Param("category") String category);

    /**
     * 更新便签完成状态和完成时间
     * 
     * @param id 便签ID
     * @param status 状态
     * @param userId 用户ID
     * @param completedAt 完成时间（当状态为completed时设置）
     * @return 更新行数
     */
    int updateStatusWithCompletedTime(@Param("id") Long id, @Param("status") String status, @Param("userId") Long userId, @Param("completedAt") java.time.LocalDateTime completedAt);
} 