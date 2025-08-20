package com.example.demo02.service;

import com.example.demo02.entity.UserPointsLog;
import com.result.Result;

import java.util.List;
import java.util.Map;

/**
 * 用户积分服务接口
 */
public interface UserPointsService {
    
    /**
     * 获取用户当前积分
     */
    Integer getCurrentPoints(Long userId);
    
    /**
     * 获取用户积分历史记录（分页）
     */
    Result<Map<String, Object>> getPointsHistory(Long userId, Integer page, Integer size, 
                                               String type, String startDate, String endDate);
    
    /**
     * 获取用户积分统计信息
     */
    Result<Map<String, Object>> getPointsStats(Long userId);
    
    /**
     * 增加用户积分
     */
    Result<String> addPoints(Long userId, Integer points, String reason, 
                           String relatedType, Long relatedId);
    
    /**
     * 消费用户积分
     */
    Result<String> consumePoints(Long userId, Integer points, String reason, 
                               String relatedType, Long relatedId);
    
    /**
     * 检查用户积分是否充足
     */
    boolean checkPointsSufficient(Long userId, Integer requiredPoints);

    /**
     * 增加用户积分
     * @param userId 用户ID
     * @param points 积分数量
     * @param type 积分类型：earn, consume, expire, gift
     * @param reason 获得原因
     * @param relatedType 关联类型：order, checkin, invite, review
     * @param relatedId 关联ID
     * @return 操作结果
     */
    boolean addUserPoints(Long userId, Integer points, String type, String reason, String relatedType, Long relatedId);

    /**
     * 消费用户积分
     * @param userId 用户ID
     * @param points 消费积分数量
     * @param reason 消费原因
     * @param relatedType 关联类型
     * @param relatedId 关联ID
     * @return 操作结果
     */
    boolean consumeUserPoints(Long userId, Integer points, String reason, String relatedType, Long relatedId);

    /**
     * 获取用户当前积分
     * @param userId 用户ID
     * @return 当前积分
     */
    Integer getUserPoints(Long userId);

    /**
     * 获取用户积分记录
     * @param userId 用户ID
     * @param limit 限制条数
     * @return 积分记录列表
     */
    List<UserPointsLog> getUserPointsLogs(Long userId, Integer limit);

    /**
     * 订单完成奖励积分
     * @param userId 用户ID
     * @param orderId 订单ID
     * @param orderAmount 订单金额
     * @return 奖励积分数
     */
    Integer rewardPointsForOrder(Long userId, Long orderId, Double orderAmount);

    /**
     * 签到奖励积分
     * @param userId 用户ID
     * @return 奖励积分数
     */
    Integer rewardPointsForCheckIn(Long userId);

    /**
     * 评价奖励积分
     * @param userId 用户ID
     * @param reviewId 评价ID
     * @return 奖励积分数
     */
    Integer rewardPointsForReview(Long userId, Long reviewId);

    /**
     * 邀请奖励积分
     * @param userId 用户ID
     * @param invitedUserId 被邀请用户ID
     * @return 奖励积分数
     */
    Integer rewardPointsForInvite(Long userId, Long invitedUserId);

    /**
     * 计算用户等级
     * @param totalExp 总经验值
     * @return 用户等级
     */
    Integer calculateUserLevel(Integer totalExp);

    boolean hasEnoughPoints(Long userId, Integer requiredPoints);

    /**
     * 更新用户等级和经验值
     * @param userId 用户ID
     * @param expToAdd 要增加的经验值
     * @return 是否升级
     */
    boolean updateUserExperience(Long userId, Integer expToAdd);

    /**
     * 检查用户今日是否已签到
     * @param userId 用户ID
     * @return 是否已签到
     */
    boolean hasCheckedInToday(Long userId);
} 