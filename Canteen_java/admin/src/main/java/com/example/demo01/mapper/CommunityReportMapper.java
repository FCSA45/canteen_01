package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.entity.community.CommunityReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 社区举报管理Mapper
 * 
 * @author System
 * @since 2025-01-21
 */
@Mapper
public interface CommunityReportMapper extends BaseMapper<CommunityReport> {
    
    /**
     * 分页查询举报列表（包含用户和目标信息）
     * @param page 分页参数
     * @param params 查询参数
     * @return 举报列表
     */
    IPage<Map<String, Object>> selectReportsPageWithDetails(@Param("page") Page<CommunityReport> page, 
                                                            @Param("params") Map<String, Object> params);
    
    /**
     * 查询举报详情（包含相关信息）
     * @param reportId 举报ID
     * @return 举报详情
     */
    Map<String, Object> selectReportDetailWithDetails(@Param("reportId") Long reportId);
    
    /**
     * 统计举报数量按状态
     * @return 统计结果
     */
    List<Map<String, Object>> countReportsByStatus();
    
    /**
     * 统计举报数量按类型
     * @return 统计结果
     */
    List<Map<String, Object>> countReportsByType();
    
    /**
     * 统计举报数量按目标类型
     * @return 统计结果
     */
    List<Map<String, Object>> countReportsByTargetType();
    
    /**
     * 批量更新举报状态
     * @param reportIds 举报ID列表
     * @param status 新状态
     * @param handlerId 处理人ID
     * @param handleResult 处理结果
     * @return 更新数量
     */
    int batchUpdateStatus(@Param("reportIds") List<Long> reportIds,
                         @Param("status") String status,
                         @Param("handlerId") Long handlerId,
                         @Param("handleResult") String handleResult);
} 