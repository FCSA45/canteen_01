package com.example.demo03.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo03.entity.Window;
import com.example.demo03.mapper.WindowMapper;
import com.example.demo03.service.WindowInfoService;
import com.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * 窗口信息管理服务实现类
 */
@Slf4j
@Service
public class WindowInfoServiceImpl implements WindowInfoService {
    
    @Autowired
    private WindowMapper windowMapper;
    
    @Override
    public Result<Map<String, Object>> getWindowDetail(Long windowId) {
        try {
            log.info("获取窗口详细信息，窗口ID: {}", windowId);
            
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }
            
            Map<String, Object> windowDetail = windowMapper.getWindowFullInfo(windowId);
            if (windowDetail == null || windowDetail.isEmpty()) {
                log.warn("窗口不存在，窗口ID: {}", windowId);
                return Result.error("窗口不存在");
            }
            
            log.info("获取窗口详细信息成功，窗口ID: {}, 窗口名称: {}", 
                    windowId, windowDetail.get("window_name"));
            
            return Result.success(windowDetail, "获取窗口详细信息成功");
            
        } catch (Exception e) {
            log.error("获取窗口详细信息失败，窗口ID: {}", windowId, e);
            return Result.error("获取窗口详细信息失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<String> updateWindowInfo(Window windowInfo) {
        try {
            log.info("更新窗口基本信息，窗口ID: {}", windowInfo.getId());
            
            if (windowInfo.getId() == null) {
                return Result.error("窗口ID不能为空");
            }
            
            // 验证窗口是否存在
            Window existingWindow = windowMapper.selectById(windowInfo.getId());
            if (existingWindow == null) {
                log.warn("窗口不存在，窗口ID: {}", windowInfo.getId());
                return Result.error("窗口不存在");
            }
            
            int updateCount = windowMapper.updateWindowInfo(windowInfo);
            if (updateCount > 0) {
                log.info("更新窗口基本信息成功，窗口ID: {}", windowInfo.getId());
                return Result.success("更新窗口信息成功");
            } else {
                log.warn("更新窗口基本信息失败，窗口ID: {}", windowInfo.getId());
                return Result.error("更新窗口信息失败");
            }
            
        } catch (Exception e) {
            log.error("更新窗口基本信息失败，窗口ID: {}", 
                    windowInfo != null ? windowInfo.getId() : null, e);
            return Result.error("更新窗口信息失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Window> getWindowInfo(Long windowId) {
        try {
            log.info("获取窗口基本信息，窗口ID: {}", windowId);
            
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }
            
            QueryWrapper<Window> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id", windowId)
                       .isNull("deleted_at");
            
            Window windowInfo = windowMapper.selectOne(queryWrapper);
            if (windowInfo == null) {
                log.warn("窗口不存在，窗口ID: {}", windowId);
                return Result.error("窗口不存在");
            }
            
            log.info("获取窗口基本信息成功，窗口ID: {}, 窗口名称: {}", 
                    windowId, windowInfo.getName());
            
            return Result.success(windowInfo, "获取窗口基本信息成功");
            
        } catch (Exception e) {
            log.error("获取窗口基本信息失败，窗口ID: {}", windowId, e);
            return Result.error("获取窗口基本信息失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<String> updateWindowImage(Long windowId, String imageUrl) {
        try {
            log.info("更新窗口图片，窗口ID: {}, 图片URL: {}", windowId, imageUrl);
            
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }
            
            if (imageUrl == null || imageUrl.trim().isEmpty()) {
                return Result.error("图片URL不能为空");
            }
            
            Window windowInfo = new Window();
            windowInfo.setId(windowId);
            windowInfo.setImage(imageUrl);
            
            int updateCount = windowMapper.updateWindowInfo(windowInfo);
            if (updateCount > 0) {
                log.info("更新窗口图片成功，窗口ID: {}", windowId);
                return Result.success("更新窗口图片成功");
            } else {
                log.warn("更新窗口图片失败，可能窗口不存在，窗口ID: {}", windowId);
                return Result.error("更新窗口图片失败，窗口不存在");
            }
            
        } catch (Exception e) {
            log.error("更新窗口图片失败，窗口ID: {}", windowId, e);
            return Result.error("更新窗口图片失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<String> updateWindowStatus(Long windowId, String status) {
        try {
            log.info("更新窗口状态，窗口ID: {}, 状态: {}", windowId, status);
            
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }
            
            if (status == null || status.trim().isEmpty()) {
                return Result.error("状态不能为空");
            }
            
            // 验证状态值
            if (!status.matches("^(open|closed|maintenance)$")) {
                return Result.error("无效的状态值，支持的状态：open、closed、maintenance");
            }
            
            Window windowInfo = new Window();
            windowInfo.setId(windowId);
            windowInfo.setStatus(status);
            
            int updateCount = windowMapper.updateWindowInfo(windowInfo);
            if (updateCount > 0) {
                log.info("更新窗口状态成功，窗口ID: {}, 状态: {}", windowId, status);
                return Result.success("更新窗口状态成功");
            } else {
                log.warn("更新窗口状态失败，可能窗口不存在，窗口ID: {}", windowId);
                return Result.error("更新窗口状态失败，窗口不存在");
            }
            
        } catch (Exception e) {
            log.error("更新窗口状态失败，窗口ID: {}", windowId, e);
            return Result.error("更新窗口状态失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<Map<String, Object>> getWindowFullInfo(Long windowId) {
        try {
            log.info("获取窗口完整信息，窗口ID: {}", windowId);
            
            if (windowId == null) {
                return Result.error("窗口ID不能为空");
            }
            
            Map<String, Object> windowFullInfo = windowMapper.getWindowFullInfo(windowId);
            if (windowFullInfo == null || windowFullInfo.isEmpty()) {
                log.warn("窗口不存在，窗口ID: {}", windowId);
                return Result.error("窗口不存在");
            }
            
            log.info("获取窗口完整信息成功，窗口ID: {}, 窗口名称: {}", 
                    windowId, windowFullInfo.get("window_name"));
            
            return Result.success(windowFullInfo, "获取窗口完整信息成功");
            
        } catch (Exception e) {
            log.error("获取窗口完整信息失败，窗口ID: {}", windowId, e);
            return Result.error("获取窗口完整信息失败：" + e.getMessage());
        }
    }
} 