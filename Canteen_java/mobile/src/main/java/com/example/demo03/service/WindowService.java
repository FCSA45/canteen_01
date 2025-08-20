package com.example.demo03.service;

import com.example.demo03.dto.WindowUpdateDTO;
import com.example.demo03.entity.Window;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 窗口服务接口
 * 移植admin模块的完整功能
 */
public interface WindowService {
    
    /**
     * 根据ID查询窗口信息
     * @param id 窗口ID
     * @return 窗口信息
     */
    Window getById(Long id);
    
    /**
     * 根据餐厅ID查询窗口列表
     * @param restaurantId 餐厅ID
     * @return 窗口列表
     */
    List<Window> getByRestaurantId(Long restaurantId);
    
    /**
     * 获取所有窗口列表（支持查询条件）
     * @param params 查询参数
     * @return 窗口列表
     */
    List<Window> getAllWindows(Map<String, Object> params);
    
    /**
     * 获取活跃窗口列表（状态为open的窗口）
     * @param restaurantId 餐厅ID
     * @return 活跃窗口列表
     */
    List<Window> getActiveWindows(Long restaurantId);
    
    /**
     * 更新窗口信息
     * @param id 窗口ID
     * @param updateDTO 更新数据
     * @return 更新后的窗口信息
     */
    Window updateWindow(Long id, WindowUpdateDTO updateDTO);
    
    /**
     * 上传窗口图片
     * @param id 窗口ID
     * @param file 图片文件
     * @return 图片URL
     */
    String uploadWindowImage(Long id, MultipartFile file);
    
    /**
     * 更新窗口状态
     * @param id 窗口ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateStatus(Long id, String status);
    
    /**
     * 批量更新窗口状态
     * @param windowIds 窗口ID列表
     * @param status 目标状态
     * @return 是否成功
     */
    boolean batchUpdateStatus(List<Long> windowIds, String status);
    
    /**
     * 获取窗口状态统计
     * @param restaurantId 餐厅ID
     * @return 状态统计Map
     */
    Map<String, Long> getWindowStatusStatistics(Long restaurantId);
    
    /**
     * 获取餐厅窗口容量统计
     * @param restaurantId 餐厅ID
     * @return 容量信息
     */
    Map<String, Object> getCapacityStatistics(Long restaurantId);
    
    /**
     * 更新窗口排队信息
     * @param windowId 窗口ID
     * @param queueCount 排队人数
     * @param avgWaitTime 平均等待时间
     * @return 是否成功
     */

    /**
     * 验证窗口编码唯一性
     * @param code 窗口编码
     * @param excludeId 排除的窗口ID
     * @return 是否可用
     */
    boolean isCodeAvailable(String code, Long excludeId);
    
    // ============= 新增的移动端方法 =============
    
    /**
     * 获取窗口基本信息（用于菜单管理页面）
     * @param windowId 窗口ID
     * @return 窗口基本信息
     */
    Map<String, Object> getWindowInfo(Long windowId);
    
    /**
     * 窗口详情查询（包含餐厅信息）
     * @param windowId 窗口ID
     * @return 窗口详情
     */
    Map<String, Object> getWindowDetail(Long windowId);
    
    /**
     * 查询窗口今日统计
     * @param windowId 窗口ID
     * @return 今日统计
     */
    Map<String, Object> getWindowTodayStats(Long windowId);
    
    /**
     * 查询窗口订单状态统计
     * @param windowId 窗口ID
     * @return 状态统计
     */
    List<Map<String, Object>> getWindowOrderStatusCount(Long windowId);
    
    /**
     * 更新窗口综合信息
     * @param id 窗口ID
     * @param name 窗口名称
     * @param windowType 窗口类型
     * @param position 位置
     * @param contactPhone 联系电话
     * @param operatingHours 营业时间
     * @param description 描述
     * @return 是否成功
     */
    boolean updateWindowComprehensive(Long id, String name, String windowType, String position,
                                      String contactPhone, String operatingHours, String description);
    
    /**
     * 查询餐厅楼层窗口列表
     * @param restaurantId 餐厅ID
     * @param floor 楼层
     * @return 窗口列表
     */
    List<Map<String, Object>> getWindowsByRestaurantAndFloor(Long restaurantId, Integer floor);
    
    /**
     * 查询热门窗口列表
     * @param limit 限制数量
     * @return 热门窗口列表
     */
    List<Map<String, Object>> getPopularWindows(Integer limit);
    
    /**
     * 查询活跃窗口列表（有订单的窗口）
     * @return 活跃窗口列表
     */
    List<Map<String, Object>> getActiveWindowsWithStats();
    
    /**
     * 更新窗口图片
     * @param id 窗口ID
     * @param imageUrl 图片URL
     * @return 是否成功
     */
    boolean updateWindowImage(Long id, String imageUrl);
} 