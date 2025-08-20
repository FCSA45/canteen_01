package com.example.demo01.service;

import com.example.demo01.dto.InventoryDTO;
import com.example.demo01.dto.RestockDTO;
import com.result.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 库存管理服务接口
 */
public interface InventoryService {
    
    /**
     * 获取库存列表
     *
     * @param page 页码
     * @param limit 每页条数
     * @param name 物料名称（可选）
     * @param category 物料分类（可选）
     * @param status 库存状态（可选）
     * @param restaurantId 餐厅ID（可选）
     * @return 结果
     */
    Result getInventoryList(Integer page, Integer limit, String name, String category, String status, Long restaurantId);
    
    /**
     * 获取餐厅列表
     *
     * @return 结果
     */
    Result getRestaurantList();
    
    /**
     * 添加物料
     *
     * @param inventoryDTO 物料数据
     * @return 结果
     */
    Result addInventory(InventoryDTO inventoryDTO);
    
    /**
     * 更新物料
     *
     * @param inventoryDTO 物料数据
     * @return 结果
     */
    Result updateInventory(InventoryDTO inventoryDTO);
    
    /**
     * 删除物料
     *
     * @param id 物料ID
     * @return 结果
     */
    Result deleteInventory(Long id);
    
    /**
     * 物料补货
     *
     * @param id 物料ID
     * @param restockDTO 补货数据
     * @return 结果
     */
    Result restockInventory(Long id, RestockDTO restockDTO);
    
    /**
     * 物料出库
     *
     * @param id 物料ID
     * @param quantity 出库数量
     * @param remark 备注
     * @return 结果
     */
    Result stockOutInventory(Long id, Double quantity, String remark);
    
    /**
     * 批量导入物料
     *
     * @param file Excel文件
     * @return 结果
     */
    Result importInventory(MultipartFile file);
    
    /**
     * 导出库存数据
     *
     * @param all 是否导出全部数据
     * @param name 物料名称（可选）
     * @param category 物料分类（可选）
     * @param status 库存状态（可选）
     * @return 导出的资源
     */
    Resource exportInventory(Boolean all, String name, String category, String status);
    
    /**
     * 获取物料操作记录
     *
     * @param id 物料ID
     * @param page 页码
     * @param limit 每页条数
     * @return 结果
     */
    Result getInventoryRecords(Long id, Integer page, Integer limit);
    
    /**
     * 获取库存预警设置
     *
     * @return 结果
     */
    Result getAlertSettings();
    
    /**
     * 更新库存预警设置
     *
     * @param settings 设置参数
     * @return 结果
     */
    Result updateAlertSettings(Map<String, Object> settings);
    
    /**
     * 获取物料类型字典
     * 
     * @return 结果
     */
    Result getMaterialTypes();
    
    /**
     * 获取库存状态字典
     * 
     * @return 结果
     */
    Result getStatusOptions();
    
    /**
     * 批量删除物料
     * 
     * @param ids 物料ID列表
     * @return 结果
     */
    Result batchDeleteInventory(Long[] ids);
    
    /**
     * 下载导入模板
     * 
     * @param response HTTP响应对象
     */
    void downloadTemplate(HttpServletResponse response);
} 