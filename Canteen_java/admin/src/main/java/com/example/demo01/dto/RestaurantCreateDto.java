package com.example.demo01.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 餐厅创建DTO
 * 
 * @author Admin
 * @since 2024-12-19
 */
@Data
public class RestaurantCreateDto {

    @NotBlank(message = "餐厅名称不能为空")
    @Size(max = 100, message = "餐厅名称长度不能超过100个字符")
    private String name;

    @NotBlank(message = "餐厅位置不能为空")
    @Size(max = 200, message = "餐厅位置长度不能超过200个字符")
    private String location;

    @NotNull(message = "楼层数不能为空")
    @Min(value = 1, message = "楼层数不能小于1")
    private Integer floors;

    @Size(max = 500, message = "餐厅描述长度不能超过500个字符")
    private String description;

    @Size(max = 500, message = "图片URL长度不能超过500个字符")
    private String imageUrl; // 单个图片URL

    @Size(max = 2000, message = "图片信息长度不能超过2000个字符")
    private String images; // JSON格式的图片URL列表（兼容）

    private String openTime; // 开始时间

    private String closeTime; // 结束时间

    private String businessHours; // 营业时间（JSON格式，兼容）

    private Integer capacity;

    private String phone;

    private Long managerId;

    private String managerName;

    @Size(max = 20, message = "状态长度不能超过20个字符")
    private String status = "open"; // open-正常营业, closed-临时关闭, renovation-装修中

    private Integer sort = 0;
} 