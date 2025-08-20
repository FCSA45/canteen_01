package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.entity.canteen.Canteens;
import com.example.demo01.service.CanteensService;
import com.example.demo01.mapper.CanteensMapper;
import org.springframework.stereotype.Service;

/**
* @author 35112
* @description 针对表【canteens(食堂表)】的数据库操作Service实现
* @createDate 2025-05-30 00:26:51
*/
@Service
public class CanteensServiceImpl extends ServiceImpl<CanteensMapper, Canteens>
    implements CanteensService{

}




