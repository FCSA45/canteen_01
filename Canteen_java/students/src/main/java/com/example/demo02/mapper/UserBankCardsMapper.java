package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.user.UserBankCards;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 35112
* @description 针对表【user_bank_cards(银行卡表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:51
* @Entity mybatis.pojo.UserBankCards
*/
@Mapper
public interface UserBankCardsMapper extends BaseMapper<UserBankCards> {

} 