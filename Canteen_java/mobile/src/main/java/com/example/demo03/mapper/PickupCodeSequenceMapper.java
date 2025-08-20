package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.PickupCodeSequence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 取餐码序号管理Mapper接口
 */
@Mapper
public interface PickupCodeSequenceMapper extends BaseMapper<PickupCodeSequence> {
    
    /**
     * 检查取餐码是否已存在
     * 
     * @param pickupCode 取餐码
     * @return 是否存在
     */
    boolean existsPickupCode(@Param("pickupCode") String pickupCode);
    
    /**
     * 清理过期的序号记录
     * 
     * @param expireDays 过期天数
     * @return 清理的记录数
     */
    int cleanupExpiredSequences(@Param("expireDays") int expireDays);
} 