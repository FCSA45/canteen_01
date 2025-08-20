package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.user.CampusUsers;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 35112
* @description 针对表【campus_users(学生/教师用户表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:52
* @Entity com.entity.user.CampusUsers
*/
@Mapper
public interface UsersMapper extends BaseMapper<CampusUsers> {

}




