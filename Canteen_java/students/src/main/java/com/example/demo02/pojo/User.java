package com.example.demo02.pojo;

import com.entity.user.CampusUsers;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * 用户实体类（CampusUsers的别名）
 * 提供更友好的API和类型转换
 */
public class User extends CampusUsers {
    
    /**
     * 获取用户真实姓名，兼容name字段
     */
    public String getName() {
        return getRealName();
    }
    
    /**
     * 设置用户真实姓名，兼容name字段
     */
    public void setName(String name) {
        setRealName(name);
    }
    
    /**
     * 获取个人简介（从nickname字段映射）
     */
    public String getBio() {
        return getNickname();
    }
    
    /**
     * 设置个人简介（映射到nickname字段）
     */
    public void setBio(String bio) {
        setNickname(bio);
    }
    
    /**
     * 获取创建时间（LocalDateTime版本）
     */
    public LocalDateTime getCreatedAtLocal() {
        Date createdAt = super.getCreatedAt();
        return createdAt != null ? createdAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
    }
    
    /**
     * 设置创建时间（LocalDateTime版本）
     */
    public void setCreatedAtLocal(LocalDateTime createdAt) {
        if (createdAt != null) {
            super.setCreatedAt(Date.from(createdAt.atZone(ZoneId.systemDefault()).toInstant()));
        } else {
            super.setCreatedAt(null);
        }
    }
    
    /**
     * 获取更新时间（LocalDateTime版本）
     */
    public LocalDateTime getUpdatedAtLocal() {
        Date updatedAt = super.getUpdatedAt();
        return updatedAt != null ? updatedAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
    }
    
    /**
     * 设置更新时间（LocalDateTime版本）
     */
    public void setUpdatedAtLocal(LocalDateTime updatedAt) {
        if (updatedAt != null) {
            super.setUpdatedAt(Date.from(updatedAt.atZone(ZoneId.systemDefault()).toInstant()));
        } else {
            super.setUpdatedAt(null);
        }
    }
    
    /**
     * 默认构造函数
     */
    public User() {
        super();
    }


} 