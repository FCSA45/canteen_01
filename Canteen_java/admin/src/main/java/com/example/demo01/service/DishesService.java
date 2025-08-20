package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.dish.Dishes;
import com.example.demo01.dto.DishDTO;
import com.result.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 菜品服务接口
 */
public interface DishesService extends IService<Dishes> {

    /**
     * 获取菜品列表
     * @param params 查询条件
     * @return 菜品列表
     */
    Result<?> getList(Map<String, Object> params);

    /**
     * 根据窗口ID获取菜品列表
     * @param windowId 窗口ID
     * @return 菜品列表
     */
    Result<?> getByWindow(Long windowId);

    /**
     * 添加菜品
     * @param dishDTO 菜品数据
     * @return 添加结果
     */
    Result<?> add(DishDTO dishDTO);

    /**
     * 更新菜品
     * @param dishDTO 菜品数据
     * @return 更新结果
     */
    Result<?> update(DishDTO dishDTO);

    /**
     * 删除菜品
     * @param id 菜品ID
     * @return 删除结果
     */
    Result<?> delete(Long id);

    /**
     * 批量删除菜品
     * @param ids 菜品ID列表
     * @return 删除结果
     */
    Result<?> batchDelete(List<Long> ids);

    /**
     * 批量更新菜品状态
     * @param ids 菜品ID列表
     * @param status 状态
     * @return 更新结果
     */
    Result<?> batchUpdateStatus(List<Long> ids, Integer status);

    /**
     * 批量更新菜品价格
     * @param ids 菜品ID列表
     * @param adjustType 调整类型：percent-百分比, amount-金额
     * @param adjustValue 调整值
     * @return 更新结果
     */
    Result<?> batchUpdatePrice(List<Long> ids, String adjustType, Double adjustValue);

    /**
     * 更新菜品库存
     * @param dishId 菜品ID
     * @param stock 库存
     * @param warningThreshold 预警阈值
     * @return 更新结果
     */
    Result<?> updateStock(Long dishId, Integer stock, Integer warningThreshold);

    /**
     * 获取菜品分类
     * @return 分类列表
     */
    Result<?> getCategories();

    /**
     * 更新菜品状态
     * @param id 菜品ID
     * @param status 状态
     * @return 更新结果
     */
    Result<?> updateStatus(Long id, Integer status);

    /**
     * 更新菜品排序
     * @param id 菜品ID
     * @param sort 排序值
     * @return 更新结果
     */
    Result<?> updateSort(Long id, Integer sort);

    /**
     * 获取菜品统计数据
     * @param params 查询条件
     * @return 统计数据
     */
    Result<?> getStatistics(Map<String, Object> params);

    /**
     * 上传菜品图片
     * @param data 图片数据
     * @return 上传结果
     */
    Result<?> uploadImage(Map<String, Object> data);

    /**
     * 导出菜品数据
     * @param params 查询条件
     * @return 导出结果
     */
    Result<?> export(Map<String, Object> params);

    /**
     * 导入菜品数据（JSON格式）
     * @param dishList 菜品数据列表
     * @return 导入结果
     */
    Result<?> importDishes(List<DishDTO> dishList);

    /**
     * 导入菜品数据（Excel文件）
     * @param file Excel文件
     * @return 导入结果
     */
    Result<?> importDishesFromExcel(MultipartFile file);

    /**
     * 批量分配菜品到窗口
     * @param ids 菜品ID列表
     * @param windowId 窗口ID
     * @return 分配结果
     */
    Result<?> batchAssignToWindow(List<Long> ids, Long windowId);
}
