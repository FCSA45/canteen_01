package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.UserBankCard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户银行卡Mapper接口
 */
@Mapper
public interface UserBankCardMapper extends BaseMapper<UserBankCard> {

    /**
     * 查询用户银行卡列表
     * 
     * @param userId 用户ID
     * @return 银行卡列表
     */
    List<UserBankCard> listByUserId(@Param("userId") Long userId);
    
    /**
     * 取消用户所有银行卡的默认状态
     * 
     * @param userId 用户ID
     * @return 影响行数
     */
    int cancelDefault(@Param("userId") Long userId);
} 