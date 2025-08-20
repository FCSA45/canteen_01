package com.example.demo02.Vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

/**
 * 楼层列表VO
 * 学生端楼层信息展示
 */
@Schema(description = "楼层列表信息")
public class FloorListVO {

    @Schema(description = "楼层ID")
    private Long id;

    @Schema(description = "餐厅ID")
    private Long restaurantId;

    @Schema(description = "餐厅名称")
    private String restaurantName;

    @Schema(description = "楼层名称")
    private String name;

    @Schema(description = "楼层级别")
    private Integer level;

    @Schema(description = "楼层描述")
    private String description;

    @Schema(description = "楼层状态")
    private String status;

    @Schema(description = "窗口数量")
    private Integer windowCount;

    @Schema(description = "营业窗口数量")
    private Integer openWindowCount;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否有电梯")
    private Boolean hasElevator;

    @Schema(description = "是否有无障碍设施")
    private Boolean isAccessible;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    // 构造函数
    public FloorListVO() {}

    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getWindowCount() {
        return windowCount;
    }

    public void setWindowCount(Integer windowCount) {
        this.windowCount = windowCount;
    }

    public Integer getOpenWindowCount() {
        return openWindowCount;
    }

    public void setOpenWindowCount(Integer openWindowCount) {
        this.openWindowCount = openWindowCount;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Boolean getHasElevator() {
        return hasElevator;
    }

    public void setHasElevator(Boolean hasElevator) {
        this.hasElevator = hasElevator;
    }

    public Boolean getIsAccessible() {
        return isAccessible;
    }

    public void setIsAccessible(Boolean isAccessible) {
        this.isAccessible = isAccessible;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
} 