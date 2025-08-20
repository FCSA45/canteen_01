package com.example.demo02.mapper;

import com.entity.user.UserBalanceLogs;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 35112
* @description 针对表【user_balance_logs(余额记录表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:51
* @Entity mybatis.pojo.UserBalanceLogs
*/
@Mapper
public interface UserBalanceLogsMapper extends BaseMapper<UserBalanceLogs> {

} 