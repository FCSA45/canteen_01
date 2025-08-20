package com.example.demo02.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 推荐日志表
 * @TableName recommendation_logs
 */
@TableName(value ="recommendation_logs")
@Data
public class RecommendationLogs {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 推荐菜品ID
     */
    private Long dishId;

    /**
     * 推荐算法：collaborative, content, popular, hybrid
     */
    private String algorithm;

    /**
     * 推荐分数
     */
    private BigDecimal score;

    /**
     * 推荐原因
     */
    private String reason;

    /**
     * 推荐位置
     */
    private Integer position;

    /**
     * 是否点击
     */
    private Integer isClicked;

    /**
     * 是否下单
     */
    private Integer isOrdered;

    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * 
     */
    private Date createdAt;
} 