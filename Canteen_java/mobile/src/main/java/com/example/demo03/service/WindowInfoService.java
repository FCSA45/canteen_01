package com.example.demo03.service;

import com.example.demo03.entity.Window;
import com.result.Result;

import java.util.Map;

/**
 * 窗口信息管理服务接口
 */
public interface WindowInfoService {
    
    /**
     * 根据窗口ID获取窗口详细信息
     * @param windowId 窗口ID
     * @return 窗口详细信息
     */
    Result<Map<String, Object>> getWindowDetail(Long windowId);
    
    /**
     * 更新窗口基本信息
     * @param windowInfo 窗口信息
     * @return 操作结果
     */
    Result<String> updateWindowInfo(Window windowInfo);
    
    /**
     * 获取窗口基本信息
     * @param windowId 窗口ID
     * @return 窗口基本信息
     */
    Result<Window> getWindowInfo(Long windowId);
    
    /**
     * 更新窗口头像/图片
     * @param windowId 窗口ID
     * @param imageUrl 图片URL
     * @return 操作结果
     */
    Result<String> updateWindowImage(Long windowId, String imageUrl);
    
    /**
     * 更新窗口状态
     * @param windowId 窗口ID
     * @param status 状态
     * @return 操作结果
     */
    Result<String> updateWindowStatus(Long windowId, String status);
    
    /**
     * 获取窗口完整信息（包含余额统计）
     * @param windowId 窗口ID
     * @return 窗口完整信息
     */
    Result<Map<String, Object>> getWindowFullInfo(Long windowId);
} 