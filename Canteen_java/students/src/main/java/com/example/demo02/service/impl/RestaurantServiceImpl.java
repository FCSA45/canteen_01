package com.example.demo02.service.impl;

import com.example.demo02.entity.Restaurant;
import com.example.demo02.mapper.RestaurantMapper;
import com.example.demo02.service.RestaurantService;
import com.example.demo02.Vo.RestaurantListVO;
import com.example.demo02.Vo.RestaurantDetailVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RestaurantServiceImpl implements RestaurantService {

    @Autowired
    private RestaurantMapper restaurantMapper;

    @Override
    public List<RestaurantListVO> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantMapper.selectAll();
        return restaurants.stream()
                .map(this::convertToRestaurantListVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<RestaurantListVO> getOpenRestaurants() {
        List<Restaurant> restaurants = restaurantMapper.selectByStatus("open");
        return restaurants.stream()
                .map(this::convertToRestaurantListVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public RestaurantDetailVO getRestaurantDetail(Long restaurantId) {
        Restaurant restaurant = restaurantMapper.selectById(restaurantId);
        if (restaurant == null) {
            return null;
        }
        
        RestaurantDetailVO detailVO = new RestaurantDetailVO();
        BeanUtils.copyProperties(restaurant, detailVO);
        
        // 获取统计信息
        try {
            Map<String, Object> stats = restaurantMapper.selectRestaurantStats(restaurantId);
            if (stats != null) {
                Object totalWindows = stats.get("totalWindows");
                if (totalWindows != null) {
                    detailVO.setWindowCount(((Number) totalWindows).intValue());
                }
                Object todayOrders = stats.get("todayOrders");
                if (todayOrders != null) {
                    detailVO.setTodayOrderCount(((Number) todayOrders).intValue());
                }
                Object totalDishes = stats.get("totalDishes");
                if (totalDishes != null) {
                    detailVO.setDishCount(((Number) totalDishes).intValue());
                }
            }
        } catch (Exception e) {
            // 如果统计查询失败，设置默认值
            detailVO.setWindowCount(0);
            detailVO.setTodayOrderCount(0);
            detailVO.setDishCount(0);
        }
        
        // 获取评分统计
        try {
            Map<String, Object> ratingStats = restaurantMapper.selectRatingStats(restaurantId);
            if (ratingStats != null && ratingStats.get("averageRating") != null) {
                BigDecimal rating = new BigDecimal(ratingStats.get("averageRating").toString());
                detailVO.setRating(rating);
                detailVO.setRatingCount(((Number) ratingStats.get("totalReviews")).intValue());
            } else {
                detailVO.setRating(BigDecimal.ZERO);
                detailVO.setRatingCount(0);
            }
        } catch (Exception e) {
            // 如果评分查询失败，设置默认值
            detailVO.setRating(BigDecimal.ZERO);
            detailVO.setRatingCount(0);
        }
        
        return detailVO;
    }

    @Override
    public List<RestaurantListVO> getRestaurantsByStatus(String status) {
        List<Restaurant> restaurants = restaurantMapper.selectByStatus(status);
        return restaurants.stream()
                .map(this::convertToRestaurantListVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<RestaurantListVO> searchRestaurants(String keyword) {
        List<Restaurant> restaurants = restaurantMapper.searchByKeyword(keyword);
        return restaurants.stream()
                .map(this::convertToRestaurantListVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<RestaurantListVO> getHighRatedRestaurants() {
        // 获取所有餐厅，然后过滤高评分
        List<Restaurant> restaurants = restaurantMapper.selectAll();
        return restaurants.stream()
                .map(this::convertToRestaurantListVO)
                .filter(vo -> vo.getRating() != null && vo.getRating().doubleValue() >= 4.0)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<RestaurantListVO> getNearbyRestaurants(Double latitude, Double longitude, Integer radius) {
        // 暂时忽略地理位置计算，返回附近餐厅
        List<Restaurant> restaurants = restaurantMapper.selectNearby(radius != null ? radius : 10);
        return restaurants.stream()
                .map(this::convertToRestaurantListVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public String getRestaurantCrowdLevel(Long restaurantId) {
        try {
            List<Map<String, Object>> trafficData = restaurantMapper.selectTrafficData(restaurantId);
            
            if (trafficData == null || trafficData.isEmpty()) {
                return "空闲";
            }
            
            // 获取当前小时的订单数
            LocalTime now = LocalTime.now();
            int currentHour = now.getHour();
            
            int currentOrderCount = 0;
            for (Map<String, Object> data : trafficData) {
                Object hourObj = data.get("hour");
                if (hourObj != null) {
                    int hour = Integer.parseInt(hourObj.toString());
                    if (hour == currentHour) {
                        Object orderCountObj = data.get("orderCount");
                        if (orderCountObj != null) {
                            currentOrderCount = ((Number) orderCountObj).intValue();
                        }
                        break;
                    }
                }
            }
            
            // 简单的拥挤程度判断逻辑
            if (currentOrderCount >= 50) {
                return "非常拥挤";
            } else if (currentOrderCount >= 30) {
                return "拥挤";
            } else if (currentOrderCount >= 15) {
                return "适中";
            } else {
                return "空闲";
            }
        } catch (Exception e) {
            return "空闲";
        }
    }

    @Override
    public Boolean isRestaurantOpen(Long restaurantId) {
        Restaurant restaurant = restaurantMapper.selectById(restaurantId);
        if (restaurant == null || !"open".equals(restaurant.getStatus())) {
            return false;
        }
        
        LocalTime now = LocalTime.now();
        LocalTime openTime = restaurant.getOpenTime();
        LocalTime closeTime = restaurant.getCloseTime();
        
        if (openTime == null || closeTime == null) {
            return true; // 如果没有设置营业时间，默认营业
        }
        
        // 处理跨日营业的情况
        if (openTime.isBefore(closeTime)) {
            return !now.isBefore(openTime) && !now.isAfter(closeTime);
        } else {
            return !now.isBefore(openTime) || !now.isAfter(closeTime);
        }
    }
    
    @Override
    public String getRestaurantStatus(Long restaurantId) {
        Restaurant restaurant = restaurantMapper.selectById(restaurantId);
        if (restaurant == null) {
            return "unknown";
        }
        return restaurant.getStatus();
    }
    
    @Override
    public List<RestaurantDetailVO.FloorVO> getRestaurantFloors(Long restaurantId) {
        try {
            List<Map<String, Object>> floorsData = restaurantMapper.selectRestaurantFloors(restaurantId);
            return floorsData.stream()
                    .map(this::convertToFloorVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            // 如果楼层查询失败，返回基于餐厅floors字段的默认楼层
            Restaurant restaurant = restaurantMapper.selectById(restaurantId);
            if (restaurant != null && restaurant.getFloors() != null) {
                List<RestaurantDetailVO.FloorVO> floors = new ArrayList<>();
                for (int i = 1; i <= restaurant.getFloors(); i++) {
                    RestaurantDetailVO.FloorVO floor = new RestaurantDetailVO.FloorVO();
                    floor.setFloorNumber(i);
                    floor.setFloorName(i + "楼");
                    floor.setDescription(i + "楼用餐区");
                    floors.add(floor);
                }
                return floors;
            }
            return new ArrayList<>();
        }
    }
    
    @Override
    public RestaurantDetailVO getRestaurantStats(Long restaurantId) {
        return getRestaurantDetail(restaurantId);
    }
    
    @Override
    public List<RestaurantListVO> getPopularRestaurants(Integer limit) {
        List<Restaurant> restaurants = restaurantMapper.selectPopular(limit != null ? limit : 10);
        return restaurants.stream()
                .map(this::convertToRestaurantListVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public Object getRestaurantTraffic(Long restaurantId) {
        try {
            return restaurantMapper.selectTrafficData(restaurantId);
        } catch (Exception e) {
            // 返回模拟数据
            List<Object> trafficData = new ArrayList<>();
            for (int hour = 6; hour <= 22; hour++) {
                java.util.Map<String, Object> hourData = new java.util.HashMap<>();
                hourData.put("hour", hour);
                hourData.put("traffic", Math.random() * 100);
                trafficData.add(hourData);
            }
            return trafficData;
        }
    }
    
    @Override
    public Object getRestaurantBusinessHours(Long restaurantId) {
        Restaurant restaurant = restaurantMapper.selectById(restaurantId);
        if (restaurant == null) {
            return null;
        }
        
        java.util.Map<String, Object> hours = new java.util.HashMap<>();
        if (restaurant.getOpenTime() != null) {
            hours.put("openTime", restaurant.getOpenTime().toString());
        }
        if (restaurant.getCloseTime() != null) {
            hours.put("closeTime", restaurant.getCloseTime().toString());
        }
        if (restaurant.getBusinessHours() != null) {
            hours.put("businessHours", restaurant.getBusinessHours());
        }
        
        return hours;
    }
    
    @Override
    public List<RestaurantListVO> getRestaurantsByRatingRange(Double minRating, Double maxRating) {
        List<Restaurant> restaurants = restaurantMapper.selectAll();
        return restaurants.stream()
                .map(this::convertToRestaurantListVO)
                .filter(vo -> {
                    if (vo.getRating() == null) return false;
                    double rating = vo.getRating().doubleValue();
                    return rating >= minRating && rating <= maxRating;
                })
                .collect(Collectors.toList());
    }
    
    @Override
    public List<RestaurantListVO> getUserFavoriteRestaurants(Long userId) {
        try {
            List<Restaurant> restaurants = restaurantMapper.selectUserFavorites(userId);
            return restaurants.stream()
                    .map(this::convertToRestaurantListVO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            // 如果收藏表不存在，返回空列表
            return new ArrayList<>();
        }
    }
    
    @Override
    public Boolean toggleRestaurantFavorite(Long userId, Long restaurantId, Boolean isFavorite) {
        try {
            if (isFavorite) {
                restaurantMapper.addUserFavorite(userId, restaurantId);
            } else {
                restaurantMapper.removeUserFavorite(userId, restaurantId);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 将Restaurant实体转换为RestaurantListVO
     */
    private RestaurantListVO convertToRestaurantListVO(Restaurant restaurant) {
        RestaurantListVO listVO = new RestaurantListVO();
        BeanUtils.copyProperties(restaurant, listVO);
        
        // 设置营业状态（基于状态和营业时间）
        listVO.setIsOpen(isRestaurantOpen(restaurant.getId()));
        
        // 设置拥挤程度
        listVO.setCrowdLevelText(getRestaurantCrowdLevel(restaurant.getId()));
        
        // 根据拥挤程度设置类型
        String crowdText = listVO.getCrowdLevelText();
        if ("非常拥挤".equals(crowdText)) {
            listVO.setCrowdLevelType("danger");
        } else if ("拥挤".equals(crowdText)) {
            listVO.setCrowdLevelType("warning");
        } else if ("适中".equals(crowdText)) {
            listVO.setCrowdLevelType("info");
        } else {
            listVO.setCrowdLevelType("success");
        }
        
        // 获取评分信息
        try {
            Map<String, Object> ratingStats = restaurantMapper.selectRatingStats(restaurant.getId());
            if (ratingStats != null && ratingStats.get("averageRating") != null) {
                BigDecimal rating = new BigDecimal(ratingStats.get("averageRating").toString());
                listVO.setRating(rating);
                listVO.setRatingCount(((Number) ratingStats.get("totalReviews")).intValue());
            } else {
                listVO.setRating(BigDecimal.ZERO);
                listVO.setRatingCount(0);
            }
        } catch (Exception e) {
            listVO.setRating(BigDecimal.ZERO);
            listVO.setRatingCount(0);
        }
        
        // 获取今日订单数
        try {
            Map<String, Object> stats = restaurantMapper.selectRestaurantStats(restaurant.getId());
            if (stats != null && stats.get("todayOrders") != null) {
                listVO.setTodayOrderCount(((Number) stats.get("todayOrders")).intValue());
            } else {
                listVO.setTodayOrderCount(0);
            }
        } catch (Exception e) {
            listVO.setTodayOrderCount(0);
        }
        
        return listVO;
    }

    /**
     * 将楼层数据转换为FloorVO
     */
    private RestaurantDetailVO.FloorVO convertToFloorVO(Map<String, Object> floorData) {
        RestaurantDetailVO.FloorVO floor = new RestaurantDetailVO.FloorVO();
        
        Object floorNumber = floorData.get("floorNumber");
        if (floorNumber != null) {
            floor.setFloorNumber(((Number) floorNumber).intValue());
        }
        
        Object floorName = floorData.get("floorName");
        if (floorName != null) {
            floor.setFloorName(floorName.toString());
        }
        
        Object description = floorData.get("description");
        if (description != null) {
            floor.setDescription(description.toString());
        }
        
        return floor;
    }
} 