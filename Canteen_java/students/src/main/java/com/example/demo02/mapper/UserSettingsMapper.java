package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.user.UserSettings;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Entity com.entity.user.UserSettings
 */
@Mapper
public interface UserSettingsMapper extends BaseMapper<UserSettings> {

} 