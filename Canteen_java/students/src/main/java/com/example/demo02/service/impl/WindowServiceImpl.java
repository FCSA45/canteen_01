package com.example.demo02.service.impl;

import com.example.demo02.service.WindowService;
import com.example.demo02.mapper.WindowMapper;
import com.example.demo02.dto.WindowDTO;
import com.example.demo02.Vo.WindowListVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

/**
 * 窗口业务服务实现类
 */
@Service
public class WindowServiceImpl implements WindowService {

    @Autowired
    private WindowMapper windowMapper;

    @Override
    public List<WindowListVO> getWindowsByRestaurant(Long restaurantId) {
        try {
            List<WindowDTO> windows = windowMapper.getWindowsByRestaurant(restaurantId);
            return convertToWindowListVO(windows);
        } catch (Exception e) {
            throw new RuntimeException("根据餐厅ID获取窗口失败", e);
        }
    }

    @Override
    public List<WindowListVO> getWindowsByFloor(Long floorId) {
        try {
            List<WindowDTO> windows = windowMapper.getWindowsByFloor(floorId);
            return convertToWindowListVO(windows);
        } catch (Exception e) {
            throw new RuntimeException("根据楼层ID获取窗口失败", e);
        }
    }

    @Override
    public List<WindowListVO> getWindowsByRestaurantAndFloor(Long restaurantId, Integer floorNumber) {
        try {
            List<WindowDTO> windows = windowMapper.getWindowsByRestaurantAndFloor(restaurantId, floorNumber);
            return convertToWindowListVO(windows);
        } catch (Exception e) {
            throw new RuntimeException("根据餐厅ID和楼层获取窗口失败", e);
        }
    }

    @Override
    public WindowListVO getWindowDetail(Long windowId) {
        try {
            WindowDTO window = windowMapper.getWindowById(windowId);
            if (window == null) {
                throw new RuntimeException("窗口不存在");
            }
            
            // 转换为WindowListVO并丰富数据
            WindowListVO windowVO = convertToWindowListVO(List.of(window)).get(0);
            
            // 获取餐厅名称（如果没有，则通过餐厅ID查询）
            if (windowVO.getRestaurantName() == null && window.getRestaurantId() != null) {
                try {
                    Map<String, Object> restaurantInfo = windowMapper.getRestaurantName(window.getRestaurantId());
                    if (restaurantInfo != null && restaurantInfo.get("name") != null) {
                        windowVO.setRestaurantName(restaurantInfo.get("name").toString());
                    }
                } catch (Exception e) {
                    // 如果获取餐厅名称失败，使用默认值
                    windowVO.setRestaurantName("食堂" + window.getRestaurantId());
                }
            }
            
            // 设置营业时间相关字段
            if (window.getBusinessHours() != null) {
                try {
                    // 这里可以解析JSON格式的营业时间，简化处理设置默认值
                    windowVO.setOpenTime("07:00");
                    windowVO.setCloseTime("21:00");
                } catch (Exception e) {
                    windowVO.setOpenTime("07:00");
                    windowVO.setCloseTime("21:00");
                }
            } else {
                windowVO.setOpenTime("07:00");
                windowVO.setCloseTime("21:00");
            }
            
            // 设置窗口类型
            if (windowVO.getWindowType() == null) {
                windowVO.setWindowType(window.getType() != null ? window.getType() : "普通窗口");
            }
            
            // 设置联系电话
            if (windowVO.getPhone() == null) {
                windowVO.setPhone(window.getPhone());
            }
            
            return windowVO;
        } catch (Exception e) {
            throw new RuntimeException("获取窗口详情失败", e);
        }
    }

    @Override
    public List<WindowListVO> searchWindows(String keyword) {
        try {
            List<WindowDTO> windows = windowMapper.searchWindows(keyword);
            return convertToWindowListVO(windows);
        } catch (Exception e) {
            throw new RuntimeException("搜索窗口失败", e);
        }
    }

    @Override
    public List<WindowListVO> getWindowsByStatus(String status) {
        try {
            List<WindowDTO> windows = windowMapper.getWindowsByStatus(status);
            return convertToWindowListVO(windows);
        } catch (Exception e) {
            throw new RuntimeException("根据状态获取窗口失败", e);
        }
    }

    @Override
    public List<WindowListVO> getWindowsByType(String type, Long restaurantId) {
        try {
            List<WindowDTO> windows = windowMapper.getWindowsByType(type, restaurantId);
            return convertToWindowListVO(windows);
        } catch (Exception e) {
            throw new RuntimeException("根据类型获取窗口失败", e);
        }
    }

    @Override
    public List<WindowListVO> getWindowsWithDishes(Long restaurantId) {
        try {
            List<WindowDTO> windows = windowMapper.getWindowsWithDishes(restaurantId);
            return convertToWindowListVO(windows);
        } catch (Exception e) {
            throw new RuntimeException("获取有菜品的窗口失败", e);
        }
    }

    @Override
    public List<WindowListVO> getWindowsByWaitTime(Integer maxWaitTime) {
        try {
            List<WindowDTO> windows = windowMapper.getWindowsByWaitTime(maxWaitTime);
            return convertToWindowListVO(windows);
        } catch (Exception e) {
            throw new RuntimeException("根据等待时间获取窗口失败", e);
        }
    }

    @Override
    public List<WindowListVO> getWindowsByRating(Double minRating) {
        try {
            List<WindowDTO> windows = windowMapper.getWindowsByRating(minRating);
            return convertToWindowListVO(windows);
        } catch (Exception e) {
            throw new RuntimeException("根据评分获取窗口失败", e);
        }
    }

    @Override
    public Map<String, Object> getWindowPerformance(Long windowId) {
        try {
            return windowMapper.getWindowPerformance(windowId);
        } catch (Exception e) {
            throw new RuntimeException("获取窗口性能统计失败", e);
        }
    }

    @Override
    public Map<String, Object> getWindowQueueInfo(Long windowId) {
        try {
            return windowMapper.getWindowQueueInfo(windowId);
        } catch (Exception e) {
            throw new RuntimeException("获取窗口排队信息失败", e);
        }
    }

    @Override
    public Boolean isWindowOpen(Long windowId) {
        try {
            return windowMapper.isWindowOpen(windowId);
        } catch (Exception e) {
            throw new RuntimeException("检查窗口营业状态失败", e);
        }
    }

    @Override
    public Map<String, Object> getWindowReviews(Long windowId, Integer page, Integer size) {
        try {
            // 参数检查和默认值设置
            if (page == null || page <= 0) page = 1;
            if (size == null || size <= 0) size = 10;
            
            // 计算offset
            int offset = (page - 1) * size;
            
            // 获取评价列表
            List<Map<String, Object>> reviews = windowMapper.getWindowReviewsList(windowId, size, offset);
            
            // 获取总数
            Integer total = windowMapper.countWindowReviews(windowId);
            
            // 计算总页数
            int totalPages = (total + size - 1) / size;
            
            // 返回标准分页格式
            Map<String, Object> result = new HashMap<>();
            result.put("records", reviews);
            result.put("total", total);
            result.put("pages", totalPages);
            result.put("current", page);
            result.put("size", size);
            result.put("hasNext", page < totalPages);
            result.put("hasPrevious", page > 1);
            
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("获取窗口评价失败：" + e.getMessage());
        }
    }

    @Override
    public List<WindowListVO> getPopularWindows(Integer limit) {
        try {
            List<WindowDTO> windows = windowMapper.getPopularWindows(limit);
            return convertToWindowListVO(windows);
        } catch (Exception e) {
            throw new RuntimeException("获取热门窗口失败", e);
        }
    }

    @Override
    public List<WindowListVO> getNearbyWindows(Double latitude, Double longitude, Integer radius) {
        try {
            List<WindowDTO> windows = windowMapper.getNearbyWindows(latitude, longitude, radius);
            return convertToWindowListVO(windows);
        } catch (Exception e) {
            throw new RuntimeException("获取附近窗口失败", e);
        }
    }

    @Override
    public List<WindowListVO> getRecommendedWindows(Long userId, Integer limit) {
        try {
            List<WindowDTO> windows = windowMapper.getRecommendedWindows(userId, limit);
            return convertToWindowListVO(windows);
        } catch (Exception e) {
            throw new RuntimeException("获取推荐窗口失败", e);
        }
    }

    @Override
    public List<Object> getWindowTodayDishes(Long windowId) {
        try {
            return windowMapper.getWindowTodayDishes(windowId);
        } catch (Exception e) {
            throw new RuntimeException("获取窗口今日菜品失败", e);
        }
    }

    @Override
    public List<Object> getWindowHistoryDishes(Long windowId, Integer days) {
        try {
            return windowMapper.getWindowHistoryDishes(windowId, days);
        } catch (Exception e) {
            throw new RuntimeException("获取窗口历史菜品失败", e);
        }
    }

    @Override
    public Long countWindowsByRestaurant(Long restaurantId) {
        try {
            return windowMapper.countWindowsByRestaurant(restaurantId);
        } catch (Exception e) {
            throw new RuntimeException("统计餐厅窗口数量失败", e);
        }
    }

    /**
     * 转换方法
     */
    private List<WindowListVO> convertToWindowListVO(List<WindowDTO> windowDTOs) {
        List<WindowListVO> result = new ArrayList<>();
        
        for (WindowDTO dto : windowDTOs) {
            WindowListVO vo = new WindowListVO();
            BeanUtils.copyProperties(dto, vo);
            
            // 设置排队信息（这里可以从 DTO 直接获取或者调用其他服务）
            vo.setQueueCount(dto.getQueueCount() != null ? dto.getQueueCount() : 0);
            vo.setEstimatedWaitTime(dto.getEstimatedWaitTime() != null ? dto.getEstimatedWaitTime() : 0);
            
            // 设置营业状态
            vo.setIsOpen(dto.getIsOpen() != null ? dto.getIsOpen() : Boolean.FALSE);
            
            // 设置图片URL，确保图片字段正确映射
            vo.setImageUrl(dto.getImageUrl());
            
            // 设置营业时间，兼容不同字段名
            if (vo.getOperatingHours() == null && dto.getBusinessHours() != null) {
                vo.setOperatingHours(dto.getBusinessHours());
            }
            
            result.add(vo);
        }
        
        return result;
    }
}
