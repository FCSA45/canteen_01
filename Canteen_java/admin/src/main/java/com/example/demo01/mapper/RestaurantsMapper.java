package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.canteen.Restaurants;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 餐厅Mapper接口
 */
@Mapper
public interface RestaurantsMapper extends BaseMapper<Restaurants> {

    /**
     * 查询所有营业中的餐厅
     *
     * @return 餐厅列表
     */
    List<Restaurants> selectAllOpen();
    
    /**
     * 根据位置查询餐厅
     *
     * @param location 位置
     * @return 餐厅列表
     */
    List<Restaurants> selectByLocation(@Param("location") String location);
    
    /**
     * 获取餐厅详情，包含楼层和窗口数量
     *
     * @param id 餐厅ID
     * @return 餐厅信息
     */
    Restaurants selectDetailById(@Param("id") Long id);

    /**
     * 获取餐厅列表（供通知发布使用）
     * 返回简化的餐厅信息，包含id、name、location等基本字段
     *
     * @return 餐厅列表
     */
    List<Map<String, Object>> selectRestaurantsForNotification();
}




