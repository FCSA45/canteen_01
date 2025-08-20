package com.example.demo02.service.impl;

import com.example.demo02.service.FloorService;
import com.example.demo02.service.WindowService;
import com.example.demo02.Vo.FloorListVO;
import com.example.demo02.Vo.FloorDetailVO;
import com.example.demo02.Vo.WindowListVO;
import com.entity.canteen.RestaurantFloors;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo02.mapper.RestaurantFloorsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

/**
 * 学生端楼层服务实现类
 * 直接操作数据库提供楼层查询功能
 */
@Service
public class FloorServiceImpl extends ServiceImpl<RestaurantFloorsMapper, RestaurantFloors> implements FloorService {

    @Autowired
    private WindowService windowService;

    @Override
    public List<FloorListVO> getFloorsByRestaurantId(Long restaurantId) {
        try {
            // 获取楼层列表
            List<RestaurantFloors> floors = baseMapper.selectByRestaurantId(restaurantId);
            
            // 获取所有楼层ID
            List<Long> floorIds = floors.stream()
                .map(RestaurantFloors::getId)
                .collect(Collectors.toList());
            
            // 一次性获取所有楼层的窗口统计信息
            Map<Long, Integer> windowCountMap = new HashMap<>();
            Map<Long, Integer> openWindowCountMap = new HashMap<>();
            
            for (Long floorId : floorIds) {
                windowCountMap.put(floorId, getWindowCountByFloor(floorId));
                openWindowCountMap.put(floorId, getOpenWindowCountByFloor(floorId));
            }
            
            // 转换为VO列表
            List<FloorListVO> floorVOList = new ArrayList<>();
            for (RestaurantFloors floor : floors) {
                FloorListVO floorVO = convertToFloorListVO(floor, windowCountMap, openWindowCountMap);
                floorVOList.add(floorVO);
            }
            
            return floorVOList;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    public FloorDetailVO getFloorDetail(Long floorId) {
        try {
            // 获取楼层基本信息
            RestaurantFloors floor = baseMapper.selectById(floorId);
            if (floor == null) {
                return null;
            }

            // 获取该楼层的窗口列表
            List<WindowListVO> windows = windowService.getWindowsByFloor(floorId);

            // 转换为详情VO
            FloorDetailVO floorDetailVO = convertToFloorDetailVO(floor, windows);
            
            return floorDetailVO;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<FloorListVO> getActiveFloors(Long restaurantId) {
        try {
            // 获取活跃楼层
            List<RestaurantFloors> activeFloors = baseMapper.selectActiveByRestaurantId(restaurantId);
            
            // 获取所有楼层ID
            List<Long> floorIds = activeFloors.stream()
                .map(RestaurantFloors::getId)
                .collect(Collectors.toList());
            
            // 一次性获取所有楼层的窗口统计信息
            Map<Long, Integer> windowCountMap = new HashMap<>();
            Map<Long, Integer> openWindowCountMap = new HashMap<>();
            
            for (Long floorId : floorIds) {
                windowCountMap.put(floorId, getWindowCountByFloor(floorId));
                openWindowCountMap.put(floorId, getOpenWindowCountByFloor(floorId));
            }
            
            // 转换为VO列表
            List<FloorListVO> floorVOList = new ArrayList<>();
            for (RestaurantFloors floor : activeFloors) {
                FloorListVO floorVO = convertToFloorListVO(floor, windowCountMap, openWindowCountMap);
                floorVOList.add(floorVO);
            }
            
            return floorVOList;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    public Boolean isFloorOpen(Long floorId) {
        try {
            RestaurantFloors floor = baseMapper.selectById(floorId);
            return floor != null && "open".equals(floor.getStatus());
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Integer getWindowCountByFloor(Long floorId) {
        try {
            Long count = baseMapper.countWindowsByFloorId(floorId);
            return count != null ? count.intValue() : 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public Integer getOpenWindowCountByFloor(Long floorId) {
        try {
            // 获取该楼层的所有窗口
            List<WindowListVO> windows = windowService.getWindowsByFloor(floorId);
            
            // 统计营业中的窗口数量
            int openCount = 0;
            for (WindowListVO window : windows) {
                if ("open".equals(window.getStatus())) {
                    openCount++;
                }
            }
            
            return openCount;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 转换为楼层列表VO
     */
    private FloorListVO convertToFloorListVO(RestaurantFloors floor, 
                                           Map<Long, Integer> windowCountMap,
                                           Map<Long, Integer> openWindowCountMap) {
        FloorListVO floorVO = new FloorListVO();
        floorVO.setId(floor.getId());
        floorVO.setRestaurantId(floor.getRestaurantId());
        floorVO.setRestaurantName("餐厅" + floor.getRestaurantId()); // 简化处理
        floorVO.setName(floor.getName());
        floorVO.setLevel(floor.getLevel());
        floorVO.setDescription(floor.getDescription());
        floorVO.setStatus(floor.getStatus());
        floorVO.setSort(floor.getSort());
        // 暂时设置为null，避免字段不存在错误
        floorVO.setHasElevator(null);
        floorVO.setIsAccessible(null);
        floorVO.setCreatedAt(floor.getCreatedAt());
        floorVO.setUpdatedAt(floor.getUpdatedAt());
        
        // 使用缓存的统计结果
        floorVO.setWindowCount(windowCountMap.getOrDefault(floor.getId(), 0));
        floorVO.setOpenWindowCount(openWindowCountMap.getOrDefault(floor.getId(), 0));
        
        return floorVO;
    }

    /**
     * 转换为楼层详情VO
     */
    private FloorDetailVO convertToFloorDetailVO(RestaurantFloors floor, List<WindowListVO> windows) {
        FloorDetailVO floorDetailVO = new FloorDetailVO();
        floorDetailVO.setId(floor.getId());
        floorDetailVO.setRestaurantId(floor.getRestaurantId());
        floorDetailVO.setRestaurantName("餐厅" + floor.getRestaurantId()); // 简化处理
        floorDetailVO.setName(floor.getName());
        floorDetailVO.setLevel(floor.getLevel());
        floorDetailVO.setDescription(floor.getDescription());
        floorDetailVO.setStatus(floor.getStatus());
        floorDetailVO.setSort(floor.getSort());
        // 暂时设置为null，避免字段不存在错误
        floorDetailVO.setHasElevator(null);
        floorDetailVO.setIsAccessible(null);
        floorDetailVO.setImages(null);
        floorDetailVO.setCapacity(null);
        floorDetailVO.setCreatedAt(floor.getCreatedAt());
        floorDetailVO.setUpdatedAt(floor.getUpdatedAt());
        
        // 设置窗口列表
        floorDetailVO.setWindows(windows);
        
        // 设置窗口统计
        FloorDetailVO.WindowStats windowStats = new FloorDetailVO.WindowStats();
        windowStats.setTotalCount(windows.size());
        
        int openCount = 0, closedCount = 0, maintenanceCount = 0, busyCount = 0;
        for (WindowListVO window : windows) {
            String status = window.getStatus();
            if ("open".equals(status)) {
                openCount++;
            } else if ("closed".equals(status)) {
                closedCount++;
            } else if ("maintenance".equals(status)) {
                maintenanceCount++;
            } else if ("busy".equals(status)) {
                busyCount++;
            }
        }
        
        windowStats.setOpenCount(openCount);
        windowStats.setClosedCount(closedCount);
        windowStats.setMaintenanceCount(maintenanceCount);
        windowStats.setBusyCount(busyCount);
        
        floorDetailVO.setWindowStats(windowStats);
        
        return floorDetailVO;
    }
} 