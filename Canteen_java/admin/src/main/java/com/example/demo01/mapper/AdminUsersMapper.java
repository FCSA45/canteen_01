package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.user.AdminUsers;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 35112
* @description 针对表【admin_users(后台管理员用户表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:50
* @Entity com.entity.user.AdminUsers
*/
@Mapper
public interface AdminUsersMapper extends BaseMapper<AdminUsers> {

}




