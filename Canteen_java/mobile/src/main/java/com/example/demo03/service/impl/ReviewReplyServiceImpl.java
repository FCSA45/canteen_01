package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo03.entity.ReviewReply;
import com.example.demo03.mapper.ReviewReplyMapper;
import com.example.demo03.service.ReviewReplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评价回复服务实现类
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Slf4j
@Service
public class ReviewReplyServiceImpl extends ServiceImpl<ReviewReplyMapper, ReviewReply> implements ReviewReplyService {

    @Autowired
    private ReviewReplyMapper reviewReplyMapper;

    @Override
    public List<ReviewReply> getReviewReplies(Long reviewId) {
        try {
            log.info("获取评价回复列表 - 评价ID: {}", reviewId);
            
            QueryWrapper<ReviewReply> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("review_id", reviewId)
                       .eq("status", "normal")
                       .orderByAsc("created_at");
            
            return this.list(queryWrapper);
            
        } catch (Exception e) {
            log.error("获取评价回复列表失败 - 评价ID: {}", reviewId, e);
            throw new RuntimeException("获取回复列表失败", e);
        }
    }

    @Override
    public List<Map<String, Object>> getReviewRepliesWithUserInfo(Long reviewId) {
        try {
            log.info("获取评价回复列表（带用户信息） - 评价ID: {}", reviewId);
            
            return reviewReplyMapper.selectReviewRepliesWithUserInfo(reviewId);
            
        } catch (Exception e) {
            log.error("获取评价回复列表（带用户信息）失败 - 评价ID: {}", reviewId, e);
            throw new RuntimeException("获取回复列表失败", e);
        }
    }

    @Override
    @Transactional
    public boolean merchantReplyToReview(Long reviewId, Long userId, String userType, String content) {
        try {
            log.info("商家回复评价 - 评价ID: {}, 用户ID: {}, 用户类型: {}", reviewId, userId, userType);
            
            // 检查是否已经回复过
            QueryWrapper<ReviewReply> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("review_id", reviewId)
                       .eq("user_type", userType)
                       .isNull("parent_id")
                       .eq("status", "normal");
            
            long existingReplyCount = this.count(queryWrapper);
            if (existingReplyCount > 0) {
                log.warn("评价已经回复过 - 评价ID: {}", reviewId);
                throw new RuntimeException("该评价已经回复过了");
            }
            
            // 创建回复
            ReviewReply reply = ReviewReply.builder()
                    .reviewId(reviewId)
                    .userId(userId)
                    .userType(userType)
                    .parentId(null) // 顶级回复
                    .content(content.trim())
                    .status("normal")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            
            boolean success = this.save(reply);
            
            if (success) {
                log.info("商家回复评价成功 - 评价ID: {}, 回复ID: {}", reviewId, reply.getId());
            } else {
                log.error("商家回复评价失败 - 评价ID: {}", reviewId);
            }
            
            return success;
            
        } catch (Exception e) {
            log.error("商家回复评价失败 - 评价ID: {}, 用户ID: {}", reviewId, userId, e);
            throw new RuntimeException("回复失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public boolean userReplyToMerchant(Long reviewId, Long parentId, Long userId, String userType, String content) {
        try {
            log.info("用户回复商家 - 评价ID: {}, 父回复ID: {}, 用户ID: {}", reviewId, parentId, userId);
            
            // 验证父回复存在
            ReviewReply parentReply = this.getById(parentId);
            if (parentReply == null || !parentReply.getReviewId().equals(reviewId)) {
                log.warn("父回复不存在或不属于该评价 - 父回复ID: {}, 评价ID: {}", parentId, reviewId);
                throw new RuntimeException("父回复不存在");
            }
            
            // 创建回复
            ReviewReply reply = ReviewReply.builder()
                    .reviewId(reviewId)
                    .userId(userId)
                    .userType(userType)
                    .parentId(parentId)
                    .content(content.trim())
                    .status("normal")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            
            boolean success = this.save(reply);
            
            if (success) {
                log.info("用户回复商家成功 - 评价ID: {}, 回复ID: {}", reviewId, reply.getId());
            } else {
                log.error("用户回复商家失败 - 评价ID: {}", reviewId);
            }
            
            return success;
            
        } catch (Exception e) {
            log.error("用户回复商家失败 - 评价ID: {}, 用户ID: {}", reviewId, userId, e);
            throw new RuntimeException("回复失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> getWindowReplyStats(Long windowId, String dateStart, String dateEnd) {
        try {
            log.info("获取窗口回复统计 - 窗口ID: {}", windowId);
            
            return reviewReplyMapper.selectWindowReplyStats(windowId, dateStart, dateEnd);
            
        } catch (Exception e) {
            log.error("获取窗口回复统计失败 - 窗口ID: {}", windowId, e);
            Map<String, Object> defaultStats = new HashMap<>();
            defaultStats.put("total_replies", 0);
            defaultStats.put("merchant_replies", 0);
            defaultStats.put("user_replies", 0);
            defaultStats.put("avg_response_time", 0);
            return defaultStats;
        }
    }

    @Override
    public Map<String, Object> getRestaurantReplyStats(Long restaurantId, String dateStart, String dateEnd) {
        try {
            log.info("获取餐厅回复统计 - 餐厅ID: {}", restaurantId);
            
            return reviewReplyMapper.selectRestaurantReplyStats(restaurantId, dateStart, dateEnd);
            
        } catch (Exception e) {
            log.error("获取餐厅回复统计失败 - 餐厅ID: {}", restaurantId, e);
            Map<String, Object> defaultStats = new HashMap<>();
            defaultStats.put("total_replies", 0);
            defaultStats.put("merchant_replies", 0);
            defaultStats.put("user_replies", 0);
            defaultStats.put("avg_response_time", 0);
            return defaultStats;
        }
    }

    @Override
    @Transactional
    public boolean deleteReply(Long replyId, Long userId, String userType) {
        try {
            log.info("删除回复 - 回复ID: {}, 操作用户: {} ({})", replyId, userId, userType);
            
            ReviewReply reply = this.getById(replyId);
            if (reply == null) {
                log.warn("回复不存在 - 回复ID: {}", replyId);
                return false;
            }
            
            // 检查权限：只有回复者本人或管理员可以删除
            if (!reply.getUserId().equals(userId) && !"admin".equals(userType)) {
                log.warn("无权限删除回复 - 回复ID: {}, 操作用户: {}", replyId, userId);
                throw new RuntimeException("无权限删除此回复");
            }
            
            // 软删除
            reply.setStatus("deleted");
            reply.setUpdatedAt(LocalDateTime.now());
            
            boolean success = this.updateById(reply);
            
            if (success) {
                log.info("删除回复成功 - 回复ID: {}", replyId);
            } else {
                log.error("删除回复失败 - 回复ID: {}", replyId);
            }
            
            return success;
            
        } catch (Exception e) {
            log.error("删除回复失败 - 回复ID: {}", replyId, e);
            throw new RuntimeException("删除回复失败: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean checkReplyPermission(Long reviewId, Long userId, String userType) {
        try {
            log.info("检查回复权限 - 评价ID: {}, 用户ID: {}, 用户类型: {}", reviewId, userId, userType);
            
            // 管理员可以回复任何评价
            if ("admin".equals(userType)) {
                return true;
            }
            
            // 窗口工作人员只能回复自己窗口的评价
            if ("window_staff".equals(userType)) {
                return reviewReplyMapper.checkWindowStaffReplyPermission(reviewId, userId);
            }
            
            // 学生只能回复自己发表的评价的商家回复
            if ("campus".equals(userType)) {
                return reviewReplyMapper.checkStudentReplyPermission(reviewId, userId);
            }
            
            return false;
            
        } catch (Exception e) {
            log.error("检查回复权限失败 - 评价ID: {}, 用户ID: {}", reviewId, userId, e);
            return false;
        }
    }
} 