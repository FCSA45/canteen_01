package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.menu.Menus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;

/**
 * 学生端使用的菜单Mapper，读取admin维护的menus表
 */
@Mapper
public interface MenusMapper extends BaseMapper<Menus> {

    /**
     * 查询指定窗口在指定日期的激活且已发布菜单
     * 优先按更新时间排序，取一条
     */
    @Select("SELECT * FROM menus WHERE window_id = #{windowId} AND date = #{date} AND is_active = 1 AND status = 'published' ORDER BY updated_at DESC LIMIT 1")
    Menus selectActiveMenuByWindowAndDate(@Param("windowId") Long windowId, @Param("date") Date date);

    /**
     * 查询当天的激活菜单（按服务端数据库当前日期判断）
     */
    @Select("SELECT * FROM menus WHERE window_id = #{windowId} AND DATE(date) = CURDATE() AND is_active = 1 AND status = 'published' ORDER BY updated_at DESC LIMIT 1")
    Menus selectTodayActiveMenuByWindow(@Param("windowId") Long windowId);

    /**
     * 查询该窗口最新的激活且发布的菜单（忽略日期，用于容错）
     */
    @Select("SELECT * FROM menus WHERE window_id = #{windowId} AND is_active = 1 AND status = 'published' ORDER BY date DESC, updated_at DESC LIMIT 1")
    Menus selectLatestActiveMenuByWindow(@Param("windowId") Long windowId);
}
