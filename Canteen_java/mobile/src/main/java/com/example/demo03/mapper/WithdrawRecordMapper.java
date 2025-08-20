package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo03.dto.WithdrawPageQueryDTO;
import com.example.demo03.entity.WithdrawRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 提现记录Mapper接口
 */
@Mapper
public interface WithdrawRecordMapper extends BaseMapper<WithdrawRecord> {

    /**
     * 分页查询用户提现记录
     * 
     * @param page 分页对象
     * @param userId 用户ID
     * @param queryDTO 查询条件
     * @return 提现记录分页数据
     */
    IPage<WithdrawRecord> pageWithdrawRecords(Page<WithdrawRecord> page, 
                                           @Param("userId") Long userId, 
                                           @Param("query") WithdrawPageQueryDTO queryDTO);
} 