package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.user.UserAddresses;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Entity com.entity.user.UserAddresses
 */
@Mapper
public interface UserAddressesMapper extends BaseMapper<UserAddresses> {

} 