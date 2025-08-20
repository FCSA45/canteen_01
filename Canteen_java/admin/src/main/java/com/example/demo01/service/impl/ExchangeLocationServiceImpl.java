package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.demo01.entity.ExchangeLocation;
import com.example.demo01.entity.ExchangeItemLocation;
import com.example.demo01.mapper.ExchangeLocationMapper;
import com.example.demo01.mapper.ExchangeItemLocationMapper;
import com.example.demo01.service.ExchangeLocationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 兑换地点Service实现类
 */
@Slf4j
@Service
public class ExchangeLocationServiceImpl implements ExchangeLocationService {

    @Autowired
    private ExchangeLocationMapper exchangeLocationMapper;

    @Autowired
    private ExchangeItemLocationMapper exchangeItemLocationMapper;

    @Override
    public Map<String, Object> getLocationPage(Map<String, Object> params) {
        try {
            // 分页参数处理
            int page = Integer.parseInt(params.getOrDefault("page", "1").toString());
            int size = Integer.parseInt(params.getOrDefault("size", "20").toString());
            int offset = (page - 1) * size;
            
            params.put("offset", offset);
            params.put("size", size);

            // 查询数据
            List<Map<String, Object>> locations = exchangeLocationMapper.selectLocationPage(params);
            Long total = exchangeLocationMapper.countLocations(params);

            Map<String, Object> result = new HashMap<>();
            result.put("locations", locations);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);

            return result;
        } catch (Exception e) {
            log.error("分页查询兑换地点失败", e);
            throw new RuntimeException("查询兑换地点失败: " + e.getMessage());
        }
    }

    @Override
    public ExchangeLocation getLocationById(Long id) {
        try {
            return exchangeLocationMapper.selectById(id);
        } catch (Exception e) {
            log.error("根据ID查询兑换地点失败: {}", id, e);
            throw new RuntimeException("查询兑换地点失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addLocation(ExchangeLocation location) {
        try {
            // 校验地点编码唯一性
            if (!checkLocationCodeUnique(location.getCode(), null)) {
                throw new RuntimeException("地点编码已存在");
            }

            // 设置默认值
            if (location.getStatus() == null) {
                location.setStatus("active");
            }
            if (location.getSort() == null) {
                location.setSort(0);
            }
            if (location.getCapacity() == null) {
                location.setCapacity(100);
            }

            location.setCreatedAt(LocalDateTime.now());
            location.setUpdatedAt(LocalDateTime.now());

            int result = exchangeLocationMapper.insert(location);
            return result > 0;
        } catch (Exception e) {
            log.error("添加兑换地点失败", e);
            throw new RuntimeException("添加兑换地点失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateLocation(ExchangeLocation location) {
        try {
            // 校验地点编码唯一性
            if (!checkLocationCodeUnique(location.getCode(), location.getId())) {
                throw new RuntimeException("地点编码已存在");
            }

            location.setUpdatedAt(LocalDateTime.now());
            int result = exchangeLocationMapper.updateById(location);
            return result > 0;
        } catch (Exception e) {
            log.error("更新兑换地点失败: {}", location.getId(), e);
            throw new RuntimeException("更新兑换地点失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteLocation(Long id) {
        try {
            // 检查是否有关联的兑换物品
            LambdaQueryWrapper<ExchangeItemLocation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ExchangeItemLocation::getLocationId, id);
            Long itemCount = exchangeItemLocationMapper.selectCount(wrapper);
            
            if (itemCount > 0) {
                throw new RuntimeException("该地点下还有兑换物品，无法删除");
            }

            // 删除地点关联关系
            exchangeItemLocationMapper.deleteByLocationId(id);
            
            // 删除地点
            int result = exchangeLocationMapper.deleteById(id);
            return result > 0;
        } catch (Exception e) {
            log.error("删除兑换地点失败: {}", id, e);
            throw new RuntimeException("删除兑换地点失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteLocations(List<Long> ids) {
        try {
            boolean allSuccess = true;
            for (Long id : ids) {
                if (!deleteLocation(id)) {
                    allSuccess = false;
                }
            }
            return allSuccess;
        } catch (Exception e) {
            log.error("批量删除兑换地点失败", e);
            throw new RuntimeException("批量删除兑换地点失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateLocationStatus(Long id, String status) {
        try {
            LambdaUpdateWrapper<ExchangeLocation> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(ExchangeLocation::getId, id)
                        .set(ExchangeLocation::getStatus, status)
                        .set(ExchangeLocation::getUpdatedAt, LocalDateTime.now());
            
            int result = exchangeLocationMapper.update(null, updateWrapper);
            return result > 0;
        } catch (Exception e) {
            log.error("更新兑换地点状态失败: {}", id, e);
            throw new RuntimeException("更新兑换地点状态失败: " + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getLocationsByItemId(Long itemId) {
        try {
            return exchangeLocationMapper.selectLocationsByItemId(itemId);
        } catch (Exception e) {
            log.error("根据物品ID查询兑换地点失败: {}", itemId, e);
            throw new RuntimeException("查询兑换地点失败");
        }
    }

    @Override
    public List<Map<String, Object>> getActiveLocations() {
        try {
            return exchangeLocationMapper.selectActiveLocations();
        } catch (Exception e) {
            log.error("查询可用兑换地点失败", e);
            throw new RuntimeException("查询兑换地点失败");
        }
    }

    @Override
    public List<Map<String, Object>> getLocationsByType(String locationType) {
        try {
            return exchangeLocationMapper.selectLocationsByType(locationType);
        } catch (Exception e) {
            log.error("根据类型查询兑换地点失败: {}", locationType, e);
            throw new RuntimeException("查询兑换地点失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setItemLocations(Long itemId, List<Long> locationIds, Long defaultLocationId) {
        try {
            // 删除原有关联关系
            exchangeItemLocationMapper.deleteByItemId(itemId);

            // 建立新的关联关系
            if (locationIds != null && !locationIds.isEmpty()) {
                List<ExchangeItemLocation> relations = locationIds.stream()
                    .map(locationId -> {
                        ExchangeItemLocation relation = new ExchangeItemLocation();
                        relation.setItemId(itemId);
                        relation.setLocationId(locationId);
                        relation.setIsDefault(Objects.equals(locationId, defaultLocationId));
                        relation.setCreatedAt(LocalDateTime.now());
                        return relation;
                    })
                    .collect(Collectors.toList());

                exchangeItemLocationMapper.batchInsert(relations);
            }

            return true;
        } catch (Exception e) {
            log.error("设置物品兑换地点失败: {}", itemId, e);
            throw new RuntimeException("设置物品兑换地点失败: " + e.getMessage());
        }
    }

    @Override
    public boolean checkLocationCodeUnique(String code, Long excludeId) {
        try {
            LambdaQueryWrapper<ExchangeLocation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ExchangeLocation::getCode, code);
            
            if (excludeId != null) {
                wrapper.ne(ExchangeLocation::getId, excludeId);
            }
            
            Long count = exchangeLocationMapper.selectCount(wrapper);
            return count == 0;
        } catch (Exception e) {
            log.error("校验地点编码唯一性失败: {}", code, e);
            return false;
        }
    }
} 