package com.example.demo01.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

import java.util.Date;

/**
 * 楼层数据传输对象
 */
@Data
public class FloorDTO {

    private Long id;

    @NotNull(message = "餐厅ID不能为空")
    private Long restaurantId;

    @NotBlank(message = "楼层名称不能为空")
    private String name;

    @NotNull(message = "楼层级别不能为空")
    @Min(value = 1, message = "楼层级别不能小于1")
    private Integer level;

    private String description;

    @Min(value = 1, message = "容纳人数不能小于1")
    private Integer capacity;

    private String status; // open, closed, maintenance

    private Integer sort;

    private Date createdAt;

    private Date updatedAt;

    // 扩展字段
    private String restaurantName; // 餐厅名称
    private Integer windowCount; // 窗口数量
    private String layoutImage; // 楼层布局图
} 