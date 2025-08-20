package com.example.demo02.service.impl;

import com.example.demo02.entity.CampusUser;
import com.example.demo02.entity.UserPointsLog;
import com.example.demo02.mapper.CampusUserMapper;
import com.example.demo02.mapper.UserPointsLogMapper;
import com.example.demo02.mapper.UserPointsMapper;
import com.example.demo02.service.UserPointsService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户积分服务实现
 */
@Service
@Slf4j
public class UserPointsServiceImpl implements UserPointsService {

    @Autowired
    private CampusUserMapper campusUserMapper;

    @Autowired
    private UserPointsLogMapper userPointsLogMapper;
    
    @Autowired
    private UserPointsMapper userPointsMapper;

    @Override
    @Transactional
    public boolean addUserPoints(Long userId, Integer points, String type, String reason, String relatedType, Long relatedId) {
        try {
            // 获取用户当前积分
            CampusUser user = campusUserMapper.selectById(userId);
            if (user == null) {
                log.error("用户不存在，用户ID: {}", userId);
                return false;
            }

            Integer currentPoints = user.getPoints() != null ? user.getPoints() : 0;
            Integer newPoints = currentPoints + points;

            // 更新用户积分
            int updateResult = campusUserMapper.updateUserPoints(userId, newPoints);
            if (updateResult <= 0) {
                log.error("更新用户积分失败，用户ID: {}", userId);
                return false;
            }

            // 记录积分变动日志
            UserPointsLog pointsLog = new UserPointsLog();
            pointsLog.setUserId(userId);
            pointsLog.setType(type);
            pointsLog.setPoints(points);
            pointsLog.setReason(reason);
            pointsLog.setRelatedType(relatedType);
            pointsLog.setRelatedId(relatedId);
            pointsLog.setBalanceBefore(currentPoints);
            pointsLog.setBalanceAfter(newPoints);
            pointsLog.setCreatedAt(new Date());

            int insertResult = userPointsLogMapper.insert(pointsLog);
            if (insertResult <= 0) {
                log.error("插入积分记录失败，用户ID: {}", userId);
                return false;
            }

            // 更新用户经验值和等级
            updateUserExperience(userId, points);

            log.info("用户积分增加成功，用户ID: {}, 积分: {}, 当前积分: {}", userId, points, newPoints);
            return true;

        } catch (Exception e) {
            log.error("增加用户积分异常，用户ID: {}, 积分: {}", userId, points, e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean consumeUserPoints(Long userId, Integer points, String reason, String relatedType, Long relatedId) {
        try {
            // 检查积分是否足够
            if (!hasEnoughPoints(userId, points)) {
                log.warn("用户积分不足，用户ID: {}, 需要积分: {}", userId, points);
                return false;
            }

            // 获取用户当前积分
            CampusUser user = campusUserMapper.selectById(userId);
            Integer currentPoints = user.getPoints();
            Integer newPoints = currentPoints - points;

            // 更新用户积分
            int updateResult = campusUserMapper.updateUserPoints(userId, newPoints);
            if (updateResult <= 0) {
                log.error("更新用户积分失败，用户ID: {}", userId);
                return false;
            }

            // 记录积分变动日志
            UserPointsLog pointsLog = new UserPointsLog();
            pointsLog.setUserId(userId);
            pointsLog.setType("consume");
            pointsLog.setPoints(-points); // 消费记录为负数
            pointsLog.setReason(reason);
            pointsLog.setRelatedType(relatedType);
            pointsLog.setRelatedId(relatedId);
            pointsLog.setBalanceBefore(currentPoints);
            pointsLog.setBalanceAfter(newPoints);
            pointsLog.setCreatedAt(new Date());

            int insertResult = userPointsLogMapper.insert(pointsLog);
            if (insertResult <= 0) {
                log.error("插入积分记录失败，用户ID: {}", userId);
                return false;
            }

            log.info("用户积分消费成功，用户ID: {}, 消费积分: {}, 剩余积分: {}", userId, points, newPoints);
            return true;

        } catch (Exception e) {
            log.error("消费用户积分异常，用户ID: {}, 积分: {}", userId, points, e);
            return false;
        }
    }

    @Override
    public Integer getUserPoints(Long userId) {
        try {
            CampusUser user = campusUserMapper.selectById(userId);
            return user != null ? (user.getPoints() != null ? user.getPoints() : 0) : 0;
        } catch (Exception e) {
            log.error("获取用户积分异常，用户ID: {}", userId, e);
            return 0;
        }
    }

    @Override
    public List<UserPointsLog> getUserPointsLogs(Long userId, Integer limit) {
        try {
            return userPointsLogMapper.selectUserPointsLogs(userId, limit);
        } catch (Exception e) {
            log.error("获取用户积分记录异常，用户ID: {}", userId, e);
            return null;
        }
    }

    @Override
    public Integer rewardPointsForOrder(Long userId, Long orderId, Double orderAmount) {
        // 订单完成奖励积分：每消费1元奖励1积分
        Integer rewardPoints = orderAmount.intValue();
        if (rewardPoints > 0) {
            addUserPoints(userId, rewardPoints, "earn", "订单完成奖励", "order", orderId);
        }
        return rewardPoints;
    }

    @Override
    public Integer rewardPointsForCheckIn(Long userId) {
        // 检查今日是否已签到
        if (hasCheckedInToday(userId)) {
            throw new RuntimeException("今日已签到，请明天再来");
        }
        
        // 签到奖励：每日10积分
        Integer rewardPoints = 10;
        addUserPoints(userId, rewardPoints, "earn", "每日签到奖励", "checkin", null);
        return rewardPoints;
    }

    @Override
    public boolean hasCheckedInToday(Long userId) {
        try {
            // 使用MyBatis-Plus查询今日签到记录
            String today = java.time.LocalDate.now().toString();
            
            // 查询今日是否有签到类型的积分记录
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UserPointsLog> queryWrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            queryWrapper.eq("user_id", userId)
                       .eq("related_type", "checkin")
                       .eq("type", "earn")
                       .like("created_at", today);
            
            Long count = userPointsLogMapper.selectCount(queryWrapper);
            return count != null && count > 0;
        } catch (Exception e) {
            log.error("检查用户今日签到状态异常，用户ID: {}", userId, e);
            return false;
        }
    }

    @Override
    public Integer rewardPointsForReview(Long userId, Long reviewId) {
        // 评价奖励：每次评价5积分
        Integer rewardPoints = 5;
        addUserPoints(userId, rewardPoints, "earn", "评价奖励", "review", reviewId);
        return rewardPoints;
    }

    @Override
    public Integer rewardPointsForInvite(Long userId, Long invitedUserId) {
        // 邀请奖励：每邀请成功一人20积分
        Integer rewardPoints = 20;
        addUserPoints(userId, rewardPoints, "earn", "邀请好友奖励", "invite", invitedUserId);
        return rewardPoints;
    }

    @Override
    public boolean hasEnoughPoints(Long userId, Integer requiredPoints) {
        return checkPointsSufficient(userId, requiredPoints);
    }

    @Override
    public Integer calculateUserLevel(Integer totalExp) {
        // 等级计算规则：每100经验值升1级
        if (totalExp == null || totalExp <= 0) {
            return 1;
        }
        return (totalExp / 100) + 1;
    }

    @Override
    @Transactional
    public boolean updateUserExperience(Long userId, Integer expToAdd) {
        try {
            CampusUser user = campusUserMapper.selectById(userId);
            if (user == null) {
                return false;
            }

            Integer currentExp = user.getExp() != null ? user.getExp() : 0;
            Integer currentLevel = user.getLevel() != null ? user.getLevel() : 1;
            
            Integer newExp = currentExp + expToAdd;
            Integer newLevel = calculateUserLevel(newExp);

            // 更新用户经验值和等级
            int updateResult = campusUserMapper.updateUserLevelAndExp(userId, newLevel, newExp);
            
            boolean levelUp = newLevel > currentLevel;
            if (levelUp) {
                log.info("用户升级！用户ID: {}, 从{}级升到{}级, 总经验: {}", userId, currentLevel, newLevel, newExp);
            }

            return updateResult > 0;

        } catch (Exception e) {
            log.error("更新用户经验值异常，用户ID: {}, 经验值: {}", userId, expToAdd, e);
            return false;
        }
    }

    @Override
    public Integer getCurrentPoints(Long userId) {
        try {
            return userPointsMapper.getCurrentPoints(userId);
        } catch (Exception e) {
            log.error("获取用户当前积分异常，用户ID: {}", userId, e);
            return 0;
        }
    }

    @Override
    public Result<Map<String, Object>> getPointsHistory(Long userId, Integer page, Integer size, 
                                                       String type, String startDate, String endDate) {
        try {
            // 计算offset
            int offset = (page - 1) * size;
            
            // 分页查询积分历史
            List<Map<String, Object>> historyList = userPointsMapper.getPointsHistoryPage(
                userId, type, startDate, endDate, offset, size);
            
            // 查询总数
            Long total = userPointsMapper.countPointsHistory(userId, type, startDate, endDate);
            
            // 组装返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", historyList);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("totalPages", (total + size - 1) / size);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取积分历史异常，用户ID: {}", userId, e);
            return Result.error("获取积分历史失败");
        }
    }

    @Override
    public Result<Map<String, Object>> getPointsStats(Long userId) {
        try {
            Map<String, Object> stats = userPointsMapper.getPointsStats(userId);
            
            // 获取当前积分
            Integer currentPoints = getCurrentPoints(userId);
            stats.put("currentPoints", currentPoints);
            
            // 计算等级
            Integer totalEarned = (Integer) stats.get("totalEarned");
            Integer level = calculateUserLevel(totalEarned != null ? totalEarned : 0);
            stats.put("level", level);
            stats.put("levelName", getLevelName(level));
            
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取积分统计异常，用户ID: {}", userId, e);
            return Result.error("获取积分统计失败");
        }
    }

    @Override
    public Result<String> addPoints(Long userId, Integer points, String reason, 
                                   String relatedType, Long relatedId) {
        try {
            Integer balanceBefore = getCurrentPoints(userId);
            Integer balanceAfter = balanceBefore + points;
            
            int result = userPointsMapper.insertPointsLog(userId, "earn", points, reason, 
                                                         relatedType, relatedId, balanceBefore, balanceAfter);
            
            if (result > 0) {
                return Result.success("积分增加成功");
            } else {
                return Result.error("积分增加失败");
            }
        } catch (Exception e) {
            log.error("增加积分异常，用户ID: {}", userId, e);
            return Result.error("积分增加失败");
        }
    }

    @Override
    public Result<String> consumePoints(Long userId, Integer points, String reason, 
                                       String relatedType, Long relatedId) {
        try {
            // 检查积分是否充足
            if (!checkPointsSufficient(userId, points)) {
                return Result.error("积分不足");
            }
            
            Integer balanceBefore = getCurrentPoints(userId);
            Integer balanceAfter = balanceBefore - points;
            
            int result = userPointsMapper.insertPointsLog(userId, "consume", points, reason, 
                                                         relatedType, relatedId, balanceBefore, balanceAfter);
            
            if (result > 0) {
                return Result.success("积分消费成功");
            } else {
                return Result.error("积分消费失败");
            }
        } catch (Exception e) {
            log.error("消费积分异常，用户ID: {}", userId, e);
            return Result.error("积分消费失败");
        }
    }

    @Override
    public boolean checkPointsSufficient(Long userId, Integer requiredPoints) {
        Integer currentPoints = getCurrentPoints(userId);
        return currentPoints >= requiredPoints;
    }

    /**
     * 获取等级名称
     */
    private String getLevelName(Integer level) {
        if (level == null || level <= 0) {
            return "新手";
        } else if (level <= 5) {
            return "青铜";
        } else if (level <= 10) {
            return "白银";
        } else if (level <= 20) {
            return "黄金";
        } else if (level <= 50) {
            return "铂金";
        } else {
            return "钻石";
        }
    }
} 