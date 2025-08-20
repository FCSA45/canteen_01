package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.user.UserThirdParty;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 35112
* @description 针对表【user_third_party(第三方账号绑定表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:52
* @Entity mybatis.pojo.UserThirdParty
*/
@Mapper
public interface UserThirdPartyMapper extends BaseMapper<UserThirdParty> {

} 