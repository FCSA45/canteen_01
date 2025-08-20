package com.example.demo01.pojo.vo;

import com.entity.canteen.Restaurants;
import lombok.Data;

import java.sql.Time;
import java.time.LocalDateTime;

/**
 * 餐厅VO，包含统计数据
 */
@Data
public class RestaurantVO {
    /**
     * 餐厅ID
     */
    private Long id;

    /**
     * 餐厅名称
     */
    private String name;

    /**
     * 餐厅位置
     */
    private String location;

    /**
     * 楼层数
     */
    private Integer floors;

    /**
     * 餐厅描述
     */
    private String description;

    /**
     * 餐厅图片URL
     */
    private String imageUrl;

    /**
     * 餐厅图片（JSON格式，兼容原有字段）
     */
    private Object images;

    /**
     * 开始营业时间
     */
    private Time openTime;

    /**
     * 结束营业时间
     */
    private Time closeTime;

    /**
     * 营业时间（JSON格式，兼容原有字段）
     */
    private Object businessHours;

    /**
     * 容纳人数
     */
    private Integer capacity;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 负责人用户ID（关联admin_users表）
     */
    private Long managerId;

    /**
     * 负责人姓名
     */
    private String managerName;

    /**
     * 状态：open-正常营业, closed-临时关闭, renovation-装修中
     */
    private String status;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 软删除时间
     */
    private LocalDateTime deletedAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 餐厅的窗口数量
     */
    private Integer windows = 0;
    
    /**
     * 餐厅的区域数量
     */
    private Integer areas = 0;
    
    /**
     * 餐厅的员工数量
     */
    private Integer staffCount = 0;

    /**
     * 从Restaurants实体转换为VO
     */
    public static RestaurantVO fromEntity(Restaurants entity) {
        if(entity == null) {
            return null;
        }

        RestaurantVO vo = new RestaurantVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setLocation(entity.getLocation());
        vo.setFloors(entity.getFloors());
        vo.setDescription(entity.getDescription());
        vo.setImageUrl(entity.getImageUrl());
        vo.setImages(entity.getImages());
        vo.setOpenTime(entity.getOpenTime());
        vo.setCloseTime(entity.getCloseTime());
        vo.setBusinessHours(entity.getBusinessHours());
        vo.setCapacity(entity.getCapacity());
        vo.setPhone(entity.getPhone());
        vo.setManagerId(entity.getManagerId());
        vo.setManagerName(entity.getManagerName());
        vo.setStatus(entity.getStatus());
        vo.setSort(entity.getSort());
        vo.setDeletedAt(entity.getDeletedAt());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }
} 