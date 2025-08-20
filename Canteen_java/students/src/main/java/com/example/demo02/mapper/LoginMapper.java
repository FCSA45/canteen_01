package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.user.CampusUsers;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录相关Mapper接口
 * @Entity com.entity.user.CampusUsers
 */
@Mapper
public interface LoginMapper extends BaseMapper<CampusUsers> {

}
