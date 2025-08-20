package com.example.demo02.Vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;
import java.util.List;

/**
 * 楼层详情VO
 * 学生端楼层详细信息展示，包含窗口信息
 */
@Schema(description = "楼层详情信息")
public class FloorDetailVO {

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

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否有电梯")
    private Boolean hasElevator;

    @Schema(description = "是否有无障碍设施")
    private Boolean isAccessible;

    @Schema(description = "楼层图片")
    private String images;

    @Schema(description = "楼层容量")
    private Integer capacity;

    @Schema(description = "当前人数")
    private Integer currentCount;

    @Schema(description = "窗口列表")
    private List<WindowListVO> windows;

    @Schema(description = "窗口统计")
    private WindowStats windowStats;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    /**
     * 窗口统计内部类
     */
    @Schema(description = "窗口统计信息")
    public static class WindowStats {
        @Schema(description = "总窗口数")
        private Integer totalCount;

        @Schema(description = "营业窗口数")
        private Integer openCount;

        @Schema(description = "关闭窗口数")
        private Integer closedCount;

        @Schema(description = "维护中窗口数")
        private Integer maintenanceCount;

        @Schema(description = "繁忙窗口数")
        private Integer busyCount;

        // 构造函数
        public WindowStats() {}

        public WindowStats(Integer totalCount, Integer openCount, Integer closedCount, 
                          Integer maintenanceCount, Integer busyCount) {
            this.totalCount = totalCount;
            this.openCount = openCount;
            this.closedCount = closedCount;
            this.maintenanceCount = maintenanceCount;
            this.busyCount = busyCount;
        }

        // Getter and Setter methods
        public Integer getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(Integer totalCount) {
            this.totalCount = totalCount;
        }

        public Integer getOpenCount() {
            return openCount;
        }

        public void setOpenCount(Integer openCount) {
            this.openCount = openCount;
        }

        public Integer getClosedCount() {
            return closedCount;
        }

        public void setClosedCount(Integer closedCount) {
            this.closedCount = closedCount;
        }

        public Integer getMaintenanceCount() {
            return maintenanceCount;
        }

        public void setMaintenanceCount(Integer maintenanceCount) {
            this.maintenanceCount = maintenanceCount;
        }

        public Integer getBusyCount() {
            return busyCount;
        }

        public void setBusyCount(Integer busyCount) {
            this.busyCount = busyCount;
        }
    }

    // 构造函数
    public FloorDetailVO() {}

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

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Integer getCurrentCount() {
        return currentCount;
    }

    public void setCurrentCount(Integer currentCount) {
        this.currentCount = currentCount;
    }

    public List<WindowListVO> getWindows() {
        return windows;
    }

    public void setWindows(List<WindowListVO> windows) {
        this.windows = windows;
    }

    public WindowStats getWindowStats() {
        return windowStats;
    }

    public void setWindowStats(WindowStats windowStats) {
        this.windowStats = windowStats;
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