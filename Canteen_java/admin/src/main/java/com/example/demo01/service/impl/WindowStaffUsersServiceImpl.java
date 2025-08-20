package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo01.mapper.WindowStaffUsersMapper;
import com.example.demo01.service.WindowStaffUsersService;
import com.entity.user.WindowStaffUsers;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 窗口员工用户服务实现类
 */
@Service
public class WindowStaffUsersServiceImpl extends ServiceImpl<WindowStaffUsersMapper, WindowStaffUsers> 
        implements WindowStaffUsersService {

    @Override
    public List<WindowStaffUsers> getStaffByRestaurantId(Long restaurantId) {
        QueryWrapper<WindowStaffUsers> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId)
                   .eq("status", 1)
                   .isNull("deleted_at")
                   .orderByAsc("created_at");
        return list(queryWrapper);
    }

    @Override
    public List<WindowStaffUsers> getStaffByWindowId(Long windowId) {
        QueryWrapper<WindowStaffUsers> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("window_id", windowId)
                   .eq("status", 1)
                   .isNull("deleted_at")
                   .orderByAsc("created_at");
        return list(queryWrapper);
    }

    @Override
    public List<WindowStaffUsers> getUnassignedStaffByRestaurant(Long restaurantId) {
        QueryWrapper<WindowStaffUsers> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurant_id", restaurantId)
                   .isNull("window_id")
                   .eq("status", 1)
                   .isNull("deleted_at")
                   .orderByAsc("created_at");
        return list(queryWrapper);
    }

    @Override
    public boolean assignStaffToWindow(Long staffId, Long windowId, Long restaurantId) {
        try {
            // 检查员工是否已分配到其他窗口
            if (isStaffAssigned(staffId)) {
                return false;
            }
            
            WindowStaffUsers staff = getById(staffId);
            if (staff == null || !staff.getStatus().equals(1) || staff.getDeletedAt() != null) {
                return false;
            }
            
            staff.setWindowId(windowId);
            staff.setRestaurantId(restaurantId);
            staff.setUpdatedAt(new Date());
            
            return updateById(staff);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean unassignStaffFromWindow(Long staffId) {
        try {
            WindowStaffUsers staff = getById(staffId);
            if (staff == null) {
                return false;
            }
            
            staff.setWindowId(null);
            staff.setUpdatedAt(new Date());
            
            return updateById(staff);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean isStaffAssigned(Long staffId) {
        QueryWrapper<WindowStaffUsers> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", staffId)
                   .isNotNull("window_id")
                   .eq("status", 1)
                   .isNull("deleted_at");
        return count(queryWrapper) > 0;
    }

    @Override
    public WindowStaffUsers getStaffByStaffId(String staffId) {
        QueryWrapper<WindowStaffUsers> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("staff_id", staffId)
                   .eq("status", 1)
                   .isNull("deleted_at");
        return getOne(queryWrapper);
    }

    @Override
    public boolean createStaff(WindowStaffUsers staff) {
        try {
            staff.setStatus(1);
            staff.setLoginCount(0);
            staff.setCreatedAt(new Date());
            staff.setUpdatedAt(new Date());
            
            return save(staff);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean updateStaff(WindowStaffUsers staff) {
        try {
            staff.setUpdatedAt(new Date());
            return updateById(staff);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean deleteStaff(Long staffId) {
        try {
            WindowStaffUsers staff = getById(staffId);
            if (staff == null) {
                return false;
            }
            
            staff.setDeletedAt(new Date());
            staff.setStatus(0);
            staff.setUpdatedAt(new Date());
            
            return updateById(staff);
        } catch (Exception e) {
            return false;
        }
    }
} 