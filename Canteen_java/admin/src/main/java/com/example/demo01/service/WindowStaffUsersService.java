package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.user.WindowStaffUsers;

import java.util.List;

/**
 * 窗口员工用户服务接口
 */
public interface WindowStaffUsersService extends IService<WindowStaffUsers> {
    
    /**
     * 根据餐厅ID获取员工列表
     */
    List<WindowStaffUsers> getStaffByRestaurantId(Long restaurantId);
    
    /**
     * 根据窗口ID获取员工列表
     */
    List<WindowStaffUsers> getStaffByWindowId(Long windowId);
    
    /**
     * 获取未分配窗口的员工（某个餐厅内的）
     */
    List<WindowStaffUsers> getUnassignedStaffByRestaurant(Long restaurantId);
    
    /**
     * 将员工分配到窗口
     */
    boolean assignStaffToWindow(Long staffId, Long windowId, Long restaurantId);
    
    /**
     * 取消员工的窗口分配
     */
    boolean unassignStaffFromWindow(Long staffId);
    
    /**
     * 检查员工是否已分配到其他窗口
     */
    boolean isStaffAssigned(Long staffId);
    
    /**
     * 根据工号获取员工信息
     */
    WindowStaffUsers getStaffByStaffId(String staffId);
    
    /**
     * 创建员工
     */
    boolean createStaff(WindowStaffUsers staff);
    
    /**
     * 更新员工信息
     */
    boolean updateStaff(WindowStaffUsers staff);
    
    /**
     * 删除员工（软删除）
     */
    boolean deleteStaff(Long staffId);
} 