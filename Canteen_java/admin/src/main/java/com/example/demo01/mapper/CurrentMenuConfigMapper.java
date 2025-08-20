package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.menu.CurrentMenuConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 当前菜单配置Mapper接口
 */
@Mapper
public interface CurrentMenuConfigMapper extends BaseMapper<CurrentMenuConfig> {

    /**
     * 根据条件查询当前菜单配置列表（包含菜品信息）
     */
    List<CurrentMenuConfig> selectActiveMenuByConditions(@Param("restaurantId") Long restaurantId,
                                                        @Param("windowId") Long windowId,
                                                        @Param("mealType") String mealType,
                                                        @Param("configDate") LocalDate configDate);

    /**
     * 根据餐厅ID和日期查询所有当前菜单配置
     */
    List<CurrentMenuConfig> selectByRestaurantAndDate(@Param("restaurantId") Long restaurantId,
                                                     @Param("configDate") LocalDate configDate);

    /**
     * 查询推荐菜品
     */
    List<CurrentMenuConfig> selectRecommendedDishes(@Param("restaurantId") Long restaurantId,
                                                   @Param("configDate") LocalDate configDate);

    /**
     * 批量插入当前菜单配置
     */
    int batchInsert(@Param("list") List<CurrentMenuConfig> configs);

    /**
     * 更新菜品配置状态
     */
    int updateConfigStatus(@Param("ids") List<Long> ids,
                          @Param("configStatus") String configStatus,
                          @Param("updatedBy") Long updatedBy);

    /**
     * 更新菜品可用状态
     */
    int updateAvailabilityStatus(@Param("ids") List<Long> ids,
                                @Param("isAvailable") Boolean isAvailable,
                                @Param("updatedBy") Long updatedBy);

    /**
     * 根据条件删除菜单配置
     */
    int deleteByConditions(@Param("restaurantId") Long restaurantId,
                          @Param("windowId") Long windowId,
                          @Param("mealType") String mealType,
                          @Param("configDate") LocalDate configDate,
                          @Param("dishIds") List<Long> dishIds);

    /**
     * 统计菜单配置信息
     */
    List<java.util.Map<String, Object>> selectMenuConfigStats(@Param("restaurantId") Long restaurantId,
                                                               @Param("configDate") LocalDate configDate);

    /**
     * 批量更新销售数量
     */
    int batchUpdateSoldCount(@Param("list") List<CurrentMenuConfig> configs);

    /**
     * 查询配置统计信息
     */
    List<java.util.Map<String, Object>> selectConfigStats(@Param("restaurantId") Long restaurantId,
                                                          @Param("startDate") LocalDate startDate,
                                                          @Param("endDate") LocalDate endDate);

    /**
     * 检查是否存在相同配置
     */
    int countExistingConfig(@Param("restaurantId") Long restaurantId,
                           @Param("windowId") Long windowId,
                           @Param("dishId") Long dishId,
                           @Param("mealType") String mealType,
                           @Param("configDate") LocalDate configDate);
}
