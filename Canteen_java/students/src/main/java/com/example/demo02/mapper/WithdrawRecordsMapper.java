package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.order.WithdrawRecords;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 35112
* @description 针对表【withdraw_records(提现记录表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:52
* @Entity mybatis.pojo.WithdrawRecords
*/
@Mapper
public interface WithdrawRecordsMapper extends BaseMapper<WithdrawRecords> {

} 