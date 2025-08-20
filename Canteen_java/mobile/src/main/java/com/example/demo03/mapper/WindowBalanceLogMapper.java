package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.WindowBalanceLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 窗口余额变动日志Mapper接口
 */
@Mapper
public interface WindowBalanceLogMapper extends BaseMapper<WindowBalanceLog> {

    /**
     * 获取窗口余额变动日志
     * @param windowId 窗口ID
     * @param limit 限制条数
     * @return 日志列表
     */
    List<WindowBalanceLog> selectWindowBalanceLogs(@Param("windowId") Long windowId, @Param("limit") Integer limit);

    /**
     * 获取窗口特定类型的余额变动日志
     * @param windowId 窗口ID
     * @param type 变动类型
     * @param limit 限制条数
     * @return 日志列表
     */
    List<WindowBalanceLog> selectWindowBalanceLogsByType(@Param("windowId") Long windowId, 
                                                        @Param("type") String type, 
                                                        @Param("limit") Integer limit);
} 