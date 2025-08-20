package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.menu.CurrentMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 当前菜单Mapper接口
 */
@Mapper
public interface CurrentMenuMapper extends BaseMapper<CurrentMenu> {

    /**
     * 根据条件查询当前菜单列表（包含菜品信息）
     */
    List<CurrentMenu> selectCurrentMenuWithDishes(@Param("restaurantId") Long restaurantId,
                                                  @Param("windowId") Long windowId,
                                                  @Param("mealType") String mealType,
                                                  @Param("menuDate") LocalDate menuDate);

    /**
     * 批量插入当前菜单
     */
    int batchInsert(@Param("list") List<CurrentMenu> currentMenus);

    /**
     * 清空指定条件的当前菜单
     */
    int clearCurrentMenu(@Param("restaurantId") Long restaurantId,
                        @Param("windowId") Long windowId,
                        @Param("mealType") String mealType,
                        @Param("menuDate") LocalDate menuDate);

    /**
     * 更新菜单状态
     */
    int updateMenuStatus(@Param("ids") List<Long> ids,
                        @Param("isAvailable") Boolean isAvailable,
                        @Param("updatedBy") Long updatedBy);
}
