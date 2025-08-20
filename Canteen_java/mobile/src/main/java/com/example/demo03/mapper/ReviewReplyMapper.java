package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.ReviewReply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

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

    /**
     * 获取评价回复列表（带用户信息）
     * @param reviewId 评价ID
     * @return 回复列表
     */
    List<Map<String, Object>> selectReviewRepliesWithUserInfo(@Param("reviewId") Long reviewId);

    /**
     * 获取窗口回复统计
     * @param windowId 窗口ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 统计数据
     */
    Map<String, Object> selectWindowReplyStats(@Param("windowId") Long windowId, 
                                              @Param("dateStart") String dateStart, 
                                              @Param("dateEnd") String dateEnd);

    /**
     * 获取餐厅回复统计
     * @param restaurantId 餐厅ID
     * @param dateStart 开始日期
     * @param dateEnd 结束日期
     * @return 统计数据
     */
    Map<String, Object> selectRestaurantReplyStats(@Param("restaurantId") Long restaurantId, 
                                                   @Param("dateStart") String dateStart, 
                                                   @Param("dateEnd") String dateEnd);

    /**
     * 检查窗口工作人员回复权限
     * @param reviewId 评价ID
     * @param userId 用户ID
     * @return 是否有权限
     */
    boolean checkWindowStaffReplyPermission(@Param("reviewId") Long reviewId, @Param("userId") Long userId);

    /**
     * 检查学生回复权限
     * @param reviewId 评价ID
     * @param userId 用户ID
     * @return 是否有权限
     */
    boolean checkStudentReplyPermission(@Param("reviewId") Long reviewId, @Param("userId") Long userId);

    /**
     * 增加回复数量
     * @param reviewId 评价ID
     * @return 影响行数
     */
    int incrementReplyCount(@Param("reviewId") Long reviewId);

    /**
     * 减少回复数量
     * @param reviewId 评价ID
     * @return 影响行数
     */
    int decrementReplyCount(@Param("reviewId") Long reviewId);
} 