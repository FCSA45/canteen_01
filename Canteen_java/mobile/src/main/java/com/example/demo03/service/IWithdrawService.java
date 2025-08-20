package com.example.demo03.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo03.dto.WithdrawApplyDTO;
import com.example.demo03.dto.WithdrawDetailDTO;
import com.example.demo03.dto.WithdrawPageQueryDTO;
import com.example.demo03.entity.WithdrawRecord;

/**
 * 提现服务接口
 */
public interface IWithdrawService {

    /**
     * 申请提现
     *
     * @param userId 用户ID
     * @param dto 提现申请DTO
     * @return 提现记录ID
     */
    Long applyWithdraw(Long userId, WithdrawApplyDTO dto);
    
    /**
     * 分页查询用户提现记录
     *
     * @param userId 用户ID
     * @param queryDTO 查询条件
     * @return 提现记录分页数据
     */
    IPage<WithdrawRecord> pageWithdrawRecords(Long userId, WithdrawPageQueryDTO queryDTO);
    
    /**
     * 获取提现详情
     *
     * @param userId 用户ID
     * @param withdrawId 提现记录ID
     * @return 提现详情DTO
     */
    WithdrawDetailDTO getWithdrawDetail(Long userId, Long withdrawId);
    
    /**
     * 取消提现申请
     *
     * @param userId 用户ID
     * @param withdrawId 提现记录ID
     * @return 是否成功
     */
    boolean cancelWithdraw(Long userId, Long withdrawId);
} 