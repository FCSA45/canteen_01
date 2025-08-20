package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.order.OrderOperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 订单操作日志Mapper接口
 * @author 35112
 * @description 针对表【order_operation_logs(订单操作日志表)】的数据库操作Mapper
 */
@Mapper
public interface OrderOperationLogMapper extends BaseMapper<OrderOperationLog> {

    /**
     * 获取订单操作日志列表
     * @param orderId 订单ID
     * @return 操作日志列表
     */
    List<Map<String, Object>> selectOrderOperationLogs(@Param("orderId") Long orderId);

    /**
     * 批量插入操作日志
     * @param logs 操作日志列表
     * @return 插入数量
     */
    int batchInsertLogs(@Param("logs") List<OrderOperationLog> logs);

    /**
     * 获取操作员的操作统计
     * @param operatorId 操作员ID
     * @param operatorType 操作员类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 操作统计
     */
    Map<String, Object> getOperatorStats(
            @Param("operatorId") Long operatorId,
            @Param("operatorType") String operatorType,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    /**
     * 获取操作类型统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 操作类型统计
     */
    List<Map<String, Object>> getOperationTypeStats(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );
} 