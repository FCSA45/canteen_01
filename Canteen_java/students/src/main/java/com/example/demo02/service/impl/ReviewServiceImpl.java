package com.example.demo02.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo02.dto.ReviewDTO;
import com.example.demo02.entity.Review;
import com.example.demo02.mapper.ReviewMapper;
import com.example.demo02.service.ReviewService;
import com.example.demo02.service.UserPointsService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 评价服务实现
 */
@Service
@Slf4j
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private UserPointsService userPointsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional
    public Long submitReview(ReviewDTO reviewDTO) {
        try {
            // 检查用户是否可以评价该订单
            if (reviewDTO.getOrderId() != null && !canReviewOrder(reviewDTO.getUserId(), reviewDTO.getOrderId())) {
                log.warn("用户无法评价该订单，用户ID: {}, 订单ID: {}", reviewDTO.getUserId(), reviewDTO.getOrderId());
                return null;
            }

            // 创建评价记录
            Review review = new Review();
            review.setUserId(reviewDTO.getUserId());
            review.setUserType(reviewDTO.getUserType() != null ? reviewDTO.getUserType() : "campus");
            review.setOrderId(reviewDTO.getOrderId());
            review.setDishId(reviewDTO.getDishId());
            review.setRestaurantId(reviewDTO.getRestaurantId());
            review.setWindowId(reviewDTO.getWindowId());
            review.setType(reviewDTO.getType());
            review.setRating(reviewDTO.getRating());
            review.setTasteRating(reviewDTO.getTasteRating());
            review.setServiceRating(reviewDTO.getServiceRating());
            review.setSpeedRating(reviewDTO.getSpeedRating());
            review.setEnvironmentRating(reviewDTO.getEnvironmentRating());
            review.setContent(reviewDTO.getContent());
            review.setIsAnonymous(reviewDTO.getIsAnonymous() != null ? reviewDTO.getIsAnonymous() : false);
            review.setStatus("normal");
            review.setLikeCount(0);
            review.setReplyCount(0);
            review.setCreatedAt(new Date());
            review.setUpdatedAt(new Date());

            // 处理图片和标签（转换为JSON字符串）
            if (reviewDTO.getImages() != null && !reviewDTO.getImages().isEmpty()) {
                try {
                    review.setImages(objectMapper.writeValueAsString(reviewDTO.getImages()));
                } catch (JsonProcessingException e) {
                    log.error("图片列表序列化失败", e);
                }
            }

            if (reviewDTO.getTags() != null && !reviewDTO.getTags().isEmpty()) {
                try {
                    review.setTags(objectMapper.writeValueAsString(reviewDTO.getTags()));
                } catch (JsonProcessingException e) {
                    log.error("标签列表序列化失败", e);
                }
            }

            // 插入评价记录
            int insertResult = reviewMapper.insert(review);
            if (insertResult <= 0) {
                log.error("插入评价记录失败，用户ID: {}", reviewDTO.getUserId());
                return null;
            }

            // 奖励积分
            if (userPointsService != null) {
                try {
                    userPointsService.rewardPointsForReview(reviewDTO.getUserId(), review.getId());
                } catch (Exception e) {
                    log.warn("评价积分奖励失败，但评价提交成功，用户ID: {}, 评价ID: {}", reviewDTO.getUserId(), review.getId(), e);
                }
            }

            log.info("提交评价成功，用户ID: {}, 评价ID: {}", reviewDTO.getUserId(), review.getId());
            return review.getId();

        } catch (Exception e) {
            log.error("提交评价异常，用户ID: {}", reviewDTO.getUserId(), e);
            throw new RuntimeException("提交评价失败", e);
        }
    }

    @Override
    public List<Review> getUserReviews(Long userId, Integer limit) {
        try {
            if (limit == null || limit <= 0) {
                limit = 10;
            }
            return reviewMapper.selectUserReviews(userId, limit);
        } catch (Exception e) {
            log.error("获取用户评价列表异常，用户ID: {}", userId, e);
            throw new RuntimeException("获取用户评价列表失败", e);
        }
    }

    @Override
    public Map<String, Object> getUserReviewsPage(Long userId, Integer page, Integer size, String type) {
        try {
            if (page == null || page <= 0) page = 1;
            if (size == null || size <= 0) size = 10;
            
            int offset = (page - 1) * size;
            List<Review> reviews = reviewMapper.selectUserReviewsPage(userId, offset, size, type);
            Integer total = reviewMapper.countUserReviews(userId, type);
            
            return Map.of(
                "data", reviews,
                "total", total,
                "current", page,
                "size", size
            );
        } catch (Exception e) {
            log.error("分页获取用户评价列表异常，用户ID: {}", userId, e);
            throw new RuntimeException("分页获取用户评价列表失败", e);
        }
    }

    @Override
    public Map<String, Object> getUserReviewsWithTimeFilter(Long userId, Integer page, Integer size, String type, String startDate, String endDate) {
        try {
            if (page == null || page <= 0) page = 1;
            if (size == null || size <= 0) size = 10;
            
            int offset = (page - 1) * size;
            List<Review> reviews = reviewMapper.selectUserReviewsWithTimeFilter(userId, offset, size, type, startDate, endDate);
            Integer total = reviewMapper.countUserReviewsWithTimeFilter(userId, type, startDate, endDate);
            
            return Map.of(
                "data", reviews,
                "total", total,
                "current", page,
                "size", size
            );
        } catch (Exception e) {
            log.error("获取用户评价列表异常（时间筛选），用户ID: {}, 开始日期: {}, 结束日期: {}", userId, startDate, endDate, e);
            throw new RuntimeException("获取用户评价列表失败", e);
        }
    }

    @Override
    public List<Review> getRestaurantReviews(Long restaurantId, Integer limit) {
        try {
            if (limit == null || limit <= 0) {
                limit = 10;
            }
            return reviewMapper.selectRestaurantReviews(restaurantId, limit);
        } catch (Exception e) {
            log.error("获取餐厅评价列表异常，餐厅ID: {}", restaurantId, e);
            throw new RuntimeException("获取餐厅评价列表失败", e);
        }
    }

    @Override
    public Map<String, Object> getRestaurantReviewsPage(Long restaurantId, Integer page, Integer size, BigDecimal minRating) {
        try {
            if (page == null || page <= 0) page = 1;
            if (size == null || size <= 0) size = 10;
            
            int offset = (page - 1) * size;
            List<Review> reviews = reviewMapper.selectRestaurantReviewsPage(restaurantId, offset, size, minRating);
            Integer total = reviewMapper.countRestaurantReviews(restaurantId);
            
            return Map.of(
                "data", reviews,
                "total", total,
                "current", page,
                "size", size
            );
        } catch (Exception e) {
            log.error("分页获取餐厅评价列表异常，餐厅ID: {}", restaurantId, e);
            throw new RuntimeException("分页获取餐厅评价列表失败", e);
        }
    }

    @Override
    public List<Review> getDishReviews(Long dishId, Integer limit) {
        try {
            if (limit == null || limit <= 0) {
                limit = 10;
            }
            return reviewMapper.selectDishReviews(dishId, limit);
        } catch (Exception e) {
            log.error("获取菜品评价列表异常，菜品ID: {}", dishId, e);
            throw new RuntimeException("获取菜品评价列表失败", e);
        }
    }

    @Override
    public Map<String, Object> getDishReviewsPage(Long dishId, Integer page, Integer size, BigDecimal minRating) {
        try {
            if (page == null || page <= 0) page = 1;
            if (size == null || size <= 0) size = 10;
            
            int offset = (page - 1) * size;
            List<Review> reviews = reviewMapper.selectDishReviewsPage(dishId, offset, size, minRating);
            Integer total = reviewMapper.countDishReviews(dishId);
            
            return Map.of(
                "data", reviews,
                "total", total,
                "current", page,
                "size", size
            );
        } catch (Exception e) {
            log.error("分页获取菜品评价列表异常，菜品ID: {}", dishId, e);
            throw new RuntimeException("分页获取菜品评价列表失败", e);
        }
    }

    @Override
    public List<Review> getWindowReviews(Long windowId, Integer limit) {
        try {
            if (limit == null || limit <= 0) {
                limit = 10;
            }
            return reviewMapper.selectWindowReviews(windowId, limit);
        } catch (Exception e) {
            log.error("获取窗口评价列表异常，窗口ID: {}", windowId, e);
            throw new RuntimeException("获取窗口评价列表失败", e);
        }
    }

    @Override
    public Map<String, Object> getWindowReviewsPage(Long windowId, Integer page, Integer size, BigDecimal minRating) {
        try {
            if (page == null || page <= 0) page = 1;
            if (size == null || size <= 0) size = 10;
            
            int offset = (page - 1) * size;
            List<Review> reviews = reviewMapper.selectWindowReviewsPage(windowId, offset, size, minRating);
            Integer total = reviewMapper.countWindowReviews(windowId, minRating);
            
            // 计算总页数
            int totalPages = (total + size - 1) / size;
            
            // 返回标准分页格式，与WindowService保持一致
            Map<String, Object> result = new HashMap<>();
            result.put("records", reviews);
            result.put("total", total);
            result.put("pages", totalPages);
            result.put("current", page);
            result.put("size", size);
            result.put("hasNext", page < totalPages);
            result.put("hasPrevious", page > 1);
            
            return result;
        } catch (Exception e) {
            log.error("分页获取窗口评价列表异常，窗口ID: {}", windowId, e);
            throw new RuntimeException("分页获取窗口评价列表失败", e);
        }
    }

    @Override
    public List<Review> getOrderReviews(Long orderId) {
        try {
            return reviewMapper.selectOrderReviews(orderId);
        } catch (Exception e) {
            log.error("获取订单评价列表异常，订单ID: {}", orderId, e);
            throw new RuntimeException("获取订单评价列表失败", e);
        }
    }

    @Override
    public BigDecimal getRestaurantAverageRating(Long restaurantId) {
        try {
            BigDecimal rating = reviewMapper.calculateRestaurantAverageRating(restaurantId);
            return rating != null ? rating : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("计算餐厅平均评分异常，餐厅ID: {}", restaurantId, e);
            return BigDecimal.ZERO;
        }
    }

    @Override
    public BigDecimal getDishAverageRating(Long dishId) {
        try {
            BigDecimal rating = reviewMapper.calculateDishAverageRating(dishId);
            return rating != null ? rating : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("计算菜品平均评分异常，菜品ID: {}", dishId, e);
            return BigDecimal.ZERO;
        }
    }

    @Override
    public BigDecimal getWindowAverageRating(Long windowId) {
        try {
            BigDecimal rating = reviewMapper.calculateWindowAverageRating(windowId);
            return rating != null ? rating : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("计算窗口平均评分异常，窗口ID: {}", windowId, e);
            return BigDecimal.ZERO;
        }
    }

    @Override
    public ReviewStatistics getRestaurantReviewStatistics(Long restaurantId) {
        try {
            ReviewStatistics statistics = new ReviewStatistics();
            
            // 获取评价总数
            Integer totalCount = reviewMapper.countRestaurantReviews(restaurantId);
            statistics.setTotalCount(totalCount);
            
            // 获取平均评分
            BigDecimal averageRating = reviewMapper.calculateRestaurantAverageRating(restaurantId);
            statistics.setAverageRating(averageRating != null ? averageRating : BigDecimal.ZERO);
            
            return statistics;
            
        } catch (Exception e) {
            log.error("获取餐厅评价统计异常，餐厅ID: {}", restaurantId, e);
            return new ReviewStatistics();
        }
    }

    @Override
    public ReviewStatistics getDishReviewStatistics(Long dishId) {
        try {
            ReviewStatistics statistics = new ReviewStatistics();
            
            // 获取评价总数
            Integer totalCount = reviewMapper.countDishReviews(dishId);
            statistics.setTotalCount(totalCount);
            
            // 获取平均评分
            BigDecimal averageRating = reviewMapper.calculateDishAverageRating(dishId);
            statistics.setAverageRating(averageRating != null ? averageRating : BigDecimal.ZERO);
            
            return statistics;
            
        } catch (Exception e) {
            log.error("获取菜品评价统计异常，菜品ID: {}", dishId, e);
            return new ReviewStatistics();
        }
    }

    @Override
    public ReviewStatistics getWindowReviewStatistics(Long windowId) {
        try {
            ReviewStatistics statistics = new ReviewStatistics();
            
            // 获取评价总数
            Integer totalCount = reviewMapper.countWindowReviews(windowId);
            statistics.setTotalCount(totalCount);
            
            // 获取平均评分
            BigDecimal averageRating = reviewMapper.calculateWindowAverageRating(windowId);
            statistics.setAverageRating(averageRating != null ? averageRating : BigDecimal.ZERO);
            
            return statistics;
            
        } catch (Exception e) {
            log.error("获取窗口评价统计异常，窗口ID: {}", windowId, e);
            return new ReviewStatistics();
        }
    }

    @Override
    @Transactional
    public boolean likeReview(Long reviewId, Long userId) {
        try {
            // 增加点赞数
            int result = reviewMapper.incrementLikeCount(reviewId);
            if (result > 0) {
                log.info("点赞评价成功，评价ID: {}, 用户ID: {}", reviewId, userId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("点赞评价异常，评价ID: {}, 用户ID: {}", reviewId, userId, e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean unlikeReview(Long reviewId, Long userId) {
        try {
            // 减少点赞数
            int result = reviewMapper.decrementLikeCount(reviewId);
            if (result > 0) {
                log.info("取消点赞评价成功，评价ID: {}, 用户ID: {}", reviewId, userId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("取消点赞评价异常，评价ID: {}, 用户ID: {}", reviewId, userId, e);
            return false;
        }
    }

    @Override
    public boolean canReviewOrder(Long userId, Long orderId) {
        try {
            Integer count = reviewMapper.checkCanReviewOrder(userId, orderId);
            // 如果没有评价记录，则可以评价
            return count != null && count == 0;
        } catch (Exception e) {
            log.error("检查订单评价状态异常，用户ID: {}, 订单ID: {}", userId, orderId, e);
            return false;
        }
    }

    @Override
    public List<Review> getRecommendedReviews(Long restaurantId, Integer limit) {
        try {
            if (limit == null || limit <= 0) {
                limit = 10;
            }
            return reviewMapper.selectLatestReviews(null, restaurantId, limit);
        } catch (Exception e) {
            log.error("获取推荐评价异常，餐厅ID: {}", restaurantId, e);
            throw new RuntimeException("获取推荐评价失败", e);
        }
    }

    @Override
    public Map<String, Object> searchReviews(String keyword, Long windowId, Long restaurantId, BigDecimal minRating, Integer page, Integer size) {
        try {
            if (page == null || page <= 0) page = 1;
            if (size == null || size <= 0) size = 10;
            
            int offset = (page - 1) * size;
            List<Review> reviews = reviewMapper.searchReviews(keyword, windowId, restaurantId, minRating, offset, size);
            Integer total = reviewMapper.countSearchReviews(keyword, windowId, restaurantId, minRating);
            
            return Map.of(
                "data", reviews,
                "total", total,
                "current", page,
                "size", size
            );
        } catch (Exception e) {
            log.error("搜索评价异常，关键词: {}", keyword, e);
            throw new RuntimeException("搜索评价失败", e);
        }
    }

    @Override
    public List<Review> getLatestReviews(Long windowId, Long restaurantId, Integer limit) {
        try {
            if (limit == null || limit <= 0) {
                limit = 10;
            }
            return reviewMapper.selectLatestReviews(windowId, restaurantId, limit);
        } catch (Exception e) {
            log.error("获取最新评价异常，窗口ID: {}, 餐厅ID: {}", windowId, restaurantId, e);
            throw new RuntimeException("获取最新评价失败", e);
        }
    }

    @Override
    public Map<String, Object> getRatingDistribution(Long windowId, Long restaurantId, Long dishId) {
        try {
            return reviewMapper.getRatingDistribution(windowId, restaurantId, dishId);
        } catch (Exception e) {
            log.error("获取评分分布异常，窗口ID: {}, 餐厅ID: {}, 菜品ID: {}", windowId, restaurantId, dishId, e);
            throw new RuntimeException("获取评分分布失败", e);
        }
    }

    @Override
    public List<Map<String, Object>> getPopularTags(Long windowId, Long restaurantId, Integer limit) {
        try {
            if (limit == null || limit <= 0) {
                limit = 10;
            }
            return reviewMapper.getPopularTags(windowId, restaurantId, limit);
        } catch (Exception e) {
            log.error("获取热门标签异常，窗口ID: {}, 餐厅ID: {}", windowId, restaurantId, e);
            throw new RuntimeException("获取热门标签失败", e);
        }
    }

    @Override
    @Transactional
    public boolean updateReview(Long reviewId, Long userId, ReviewDTO reviewDTO) {
        try {
            // 检查评价是否属于该用户
            Review existingReview = reviewMapper.selectById(reviewId);
            if (existingReview == null || !existingReview.getUserId().equals(userId)) {
                log.warn("用户无权修改此评价，评价ID: {}, 用户ID: {}", reviewId, userId);
                return false;
            }

            // 更新评价信息
            Review review = new Review();
            review.setId(reviewId);
            review.setRating(reviewDTO.getRating());
            review.setTasteRating(reviewDTO.getTasteRating());
            review.setServiceRating(reviewDTO.getServiceRating());
            review.setSpeedRating(reviewDTO.getSpeedRating());
            review.setEnvironmentRating(reviewDTO.getEnvironmentRating());
            review.setContent(reviewDTO.getContent());
            review.setIsAnonymous(reviewDTO.getIsAnonymous());

            // 处理图片和标签
            if (reviewDTO.getImages() != null) {
                try {
                    review.setImages(objectMapper.writeValueAsString(reviewDTO.getImages()));
                } catch (JsonProcessingException e) {
                    log.error("图片列表序列化失败", e);
                }
            }

            if (reviewDTO.getTags() != null) {
                try {
                    review.setTags(objectMapper.writeValueAsString(reviewDTO.getTags()));
                } catch (JsonProcessingException e) {
                    log.error("标签列表序列化失败", e);
                }
            }

            int result = reviewMapper.updateById(review);
            if (result > 0) {
                log.info("修改评价成功，评价ID: {}, 用户ID: {}", reviewId, userId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("修改评价异常，评价ID: {}, 用户ID: {}", reviewId, userId, e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean deleteReview(Long reviewId, Long userId) {
        try {
            int result = reviewMapper.softDeleteReview(reviewId, userId);
            if (result > 0) {
                log.info("删除评价成功，评价ID: {}, 用户ID: {}", reviewId, userId);
                return true;
            }
            log.warn("删除评价失败，可能评价不存在或无权限，评价ID: {}, 用户ID: {}", reviewId, userId);
            return false;
        } catch (Exception e) {
            log.error("删除评价异常，评价ID: {}, 用户ID: {}", reviewId, userId, e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean hideReview(Long reviewId, Long operatorId) {
        try {
            int result = reviewMapper.hideReview(reviewId, operatorId);
            if (result > 0) {
                log.info("隐藏评价成功，评价ID: {}, 操作员ID: {}", reviewId, operatorId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("隐藏评价异常，评价ID: {}, 操作员ID: {}", reviewId, operatorId, e);
            return false;
        }
    }

    @Override
    public Review getReviewById(Long reviewId) {
        try {
            return reviewMapper.selectById(reviewId);
        } catch (Exception e) {
            log.error("根据ID获取评价异常，评价ID: {}", reviewId, e);
            return null;
        }
    }
} 