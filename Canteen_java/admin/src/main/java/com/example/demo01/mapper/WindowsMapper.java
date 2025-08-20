package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.canteen.Windows;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 窗口Mapper接口
 */
@Mapper
public interface WindowsMapper extends BaseMapper<Windows> {
    
    /**
     * 根据餐厅ID查询窗口列表
     * 
     * @param restaurantId 餐厅ID
     * @return 窗口列表
     */
    List<Windows> selectByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    /**
     * 根据楼层ID查询窗口列表
     * 
     * @param floorId 楼层ID
     * @return 窗口列表
     */
    List<Windows> selectByFloorId(@Param("floorId") Long floorId);
    
    /**
     * 查询热门窗口列表
     * 
     * @param limit 限制数量
     * @return 窗口列表
     */
    List<Windows> selectHotWindows(@Param("limit") Integer limit);
}




