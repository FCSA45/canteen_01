package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo02.entity.OrderReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 订单评价Mapper
 */
@Mapper
public interface OrderReviewMapper extends BaseMapper<OrderReview> {
    
    /**
     * 分页查询订单评价
     */
    IPage<OrderReview> selectOrderReviews(@Param("page") Page<OrderReview> page,
                                          @Param("restaurantId") Long restaurantId,
                                          @Param("windowId") Long windowId,
                                          @Param("rating") Integer rating);
    
    /**
     * 查询用户的评价记录
     */
    IPage<OrderReview> selectUserReviews(@Param("page") Page<OrderReview> page,
                                         @Param("userId") Long userId);
    
    /**
     * 根据订单ID查询评价
     */
    OrderReview selectByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 获取餐厅/窗口的评价统计
     */
    Map<String, Object> selectReviewStats(@Param("restaurantId") Long restaurantId,
                                          @Param("windowId") Long windowId);
    
    /**
     * 获取推荐评价列表
     */
    List<OrderReview> selectRecommendedReviews(@Param("restaurantId") Long restaurantId,
                                               @Param("limit") Integer limit);
} 