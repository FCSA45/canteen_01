package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.AutoAcceptConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 自动接单配置Mapper接口
 */
@Mapper
public interface AutoAcceptConfigMapper extends BaseMapper<AutoAcceptConfig> {

    /**
     * 根据窗口ID查询配置
     * @param windowId 窗口ID
     * @return 自动接单配置
     */
    @Select("SELECT * FROM auto_accept_config WHERE window_id = #{windowId}")
    AutoAcceptConfig selectByWindowId(@Param("windowId") Long windowId);

    /**
     * 根据窗口ID更新启用状态
     * @param windowId 窗口ID
     * @param enabled 是否启用
     * @return 更新行数
     */
    @Update("UPDATE auto_accept_config SET enabled = #{enabled}, updated_at = NOW() WHERE window_id = #{windowId}")
    int updateEnabledByWindowId(@Param("windowId") Long windowId, @Param("enabled") Boolean enabled);

    /**
     * 根据窗口ID更新默认预计时间
     * @param windowId 窗口ID
     * @param estimatedTime 预计时间
     * @return 更新行数
     */
    @Update("UPDATE auto_accept_config SET default_estimated_time = #{estimatedTime}, updated_at = NOW() WHERE window_id = #{windowId}")
    int updateEstimatedTimeByWindowId(@Param("windowId") Long windowId, @Param("estimatedTime") Integer estimatedTime);

    /**
     * 根据窗口ID更新自动接单延迟时间
     * @param windowId 窗口ID
     * @param delaySeconds 延迟秒数
     * @return 更新行数
     */
    @Update("UPDATE auto_accept_config SET auto_accept_delay = #{delaySeconds}, updated_at = NOW() WHERE window_id = #{windowId}")
    int updateDelayByWindowId(@Param("windowId") Long windowId, @Param("delaySeconds") Integer delaySeconds);

    /**
     * 查询所有启用自动接单的窗口配置
     * @return 启用自动接单的配置列表
     */
    @Select("SELECT * FROM auto_accept_config WHERE enabled = 1")
    List<AutoAcceptConfig> selectAllEnabled();

    /**
     * 批量查询指定窗口的配置
     * @param windowIds 窗口ID列表
     * @return 配置列表
     */
    List<AutoAcceptConfig> selectByWindowIds(@Param("windowIds") List<Long> windowIds);

    /**
     * 插入或更新配置（使用ON DUPLICATE KEY UPDATE）
     * @param config 配置对象
     * @return 影响行数
     */
    int insertOrUpdateConfig(AutoAcceptConfig config);
} 