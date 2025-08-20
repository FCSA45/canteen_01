package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.user.UserPointsLogs;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 35112
* @description 针对表【user_points_logs(积分记录表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:51
* @Entity mybatis.pojo.UserPointsLogs
*/
@Mapper
public interface UserPointsLogsMapper extends BaseMapper<UserPointsLogs> {

} 