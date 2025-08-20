package com.example.demo02.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.system.ReviewReplies;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 35112
* @description 针对表【review_replies(评价回复表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:51
* @Entity com.entity.system.ReviewReplies
*/
@Mapper
public interface ReviewRepliesMapper extends BaseMapper<ReviewReplies> {

} 