package com.example.demo03.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo03.entity.WindowAdmin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 窗口员工数据访问层
 */
@Mapper
public interface WindowAdminMapper extends BaseMapper<WindowAdmin> {
    
    /**
     * 根据工号查询员工
     */
    @Select("SELECT * FROM window_staff_users WHERE staff_id = #{staffId} AND status = 1 AND deleted_at IS NULL")
    WindowAdmin findByStaffId(@Param("staffId") String staffId);
    
    /**
     * 根据手机号查询员工
     */
    @Select("SELECT * FROM window_staff_users WHERE phone = #{phone} AND status = 1 AND deleted_at IS NULL")
    WindowAdmin findByPhone(@Param("phone") String phone);
    
    /**
     * 根据用户名查询员工
     */
    @Select("SELECT * FROM window_staff_users WHERE username = #{username} AND status = 1 AND deleted_at IS NULL")
    WindowAdmin findByUsername(@Param("username") String username);
    
    /**
     * 根据邮箱查询员工
     */
    @Select("SELECT * FROM window_staff_users WHERE email = #{email} AND status = 1 AND deleted_at IS NULL")
    WindowAdmin findByEmail(@Param("email") String email);
    
    /**
     * 更新最后登录信息
     */
    @Update("UPDATE window_staff_users SET last_login_at = NOW(), last_login_ip = #{ip}, login_count = login_count + 1 WHERE id = #{id}")
    int updateLastLoginInfo(@Param("id") Long id, @Param("ip") String ip);
    
    /**
     * 更新密码
     */
    @Update("UPDATE window_staff_users SET password = #{password}, updated_at = NOW() WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);
    
    /**
     * 根据手机号更新密码
     */
    @Update("UPDATE window_staff_users SET password = #{password}, updated_at = NOW() WHERE phone = #{phone}")
    int updatePasswordByPhone(@Param("phone") String phone, @Param("password") String password);
    
    /**
     * 根据手机号查询员工（忽略状态，用于忘记密码功能）
     */
    @Select("SELECT * FROM window_staff_users WHERE phone = #{phone} AND deleted_at IS NULL")
    WindowAdmin findByPhoneIgnoreStatus(@Param("phone") String phone);
    
    /**
     * 根据工号查询员工（忽略状态）
     */
    @Select("SELECT * FROM window_staff_users WHERE staff_id = #{staffId} AND deleted_at IS NULL")
    WindowAdmin findByStaffIdIgnoreStatus(@Param("staffId") String staffId);
    
    /**
     * 根据用户名查询员工（忽略状态）
     */
    @Select("SELECT * FROM window_staff_users WHERE username = #{username} AND deleted_at IS NULL")
    WindowAdmin findByUsernameIgnoreStatus(@Param("username") String username);

    /**
     * 根据邮箱查询员工（忽略状态）
     */
    @Select("SELECT * FROM window_staff_users WHERE email = #{email} AND deleted_at IS NULL")
    WindowAdmin findByEmailIgnoreStatus(@Param("email") String email);
} 