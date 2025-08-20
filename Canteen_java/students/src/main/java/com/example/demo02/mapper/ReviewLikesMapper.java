package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.system.ReviewLikes;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 35112
* @description 针对表【review_likes(评价点赞表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:51
* @Entity com.entity.system.ReviewLikes
*/
@Mapper
public interface ReviewLikesMapper extends BaseMapper<ReviewLikes> {

} 