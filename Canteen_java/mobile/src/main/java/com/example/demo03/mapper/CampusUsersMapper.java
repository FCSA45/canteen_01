package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.user.CampusUsers;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 学生用户信息Mapper接口
 */
@Mapper
public interface CampusUsersMapper extends BaseMapper<CampusUsers> {
    
    /**
     * 根据用户ID查询用户真实姓名
     * @param userId 用户ID
     * @return 用户真实姓名
     */
    @Select("SELECT real_name FROM campus_users WHERE id = #{userId} AND deleted_at IS NULL")
    String getRealNameById(@Param("userId") Long userId);
    
    /**
     * 根据用户ID查询完整用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    @Select("SELECT * FROM campus_users WHERE id = #{userId} AND deleted_at IS NULL")
    CampusUsers selectByUserId(@Param("userId") Long userId);
} 