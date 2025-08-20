package com.example.demo02.mapper;

import com.example.demo02.pojo.User;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

/**
 * 用户信息Mapper接口
 */
@Repository
@Mapper
public interface UserMapper {
    
    /**
     * 根据ID查找用户
     */
    @Select("SELECT * FROM campus_users WHERE id = #{id} AND deleted_at IS NULL")
    User findById(@Param("id") Long id);
    
    /**
     * 根据手机号查找用户
     */
    @Select("SELECT * FROM campus_users WHERE phone = #{phone} AND deleted_at IS NULL")
    User findByPhone(@Param("phone") String phone);
    
    /**
     * 根据邮箱查找用户
     */
    @Select("SELECT * FROM campus_users WHERE email = #{email} AND deleted_at IS NULL")
    User findByEmail(@Param("email") String email);
    
    /**
     * 更新用户信息
     */
    @Update({
        "<script>",
        "UPDATE campus_users SET",
        "<if test='name != null'>real_name = #{name},</if>",
        "<if test='phone != null'>phone = #{phone},</if>",
        "<if test='email != null'>email = #{email},</if>",
        "<if test='bio != null'>nickname = #{bio},</if>",
        "<if test='avatar != null'>avatar = #{avatar},</if>",
        "updated_at = #{updatedAt}",
        "WHERE id = #{id}",
        "</script>"
    })
    int updateUserInfo(User user);
    
    /**
     * 更新用户头像
     */
    @Update("UPDATE campus_users SET avatar = #{avatar}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar, @Param("updatedAt") java.util.Date updatedAt);
} 