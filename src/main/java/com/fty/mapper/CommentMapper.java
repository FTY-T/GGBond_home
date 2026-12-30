package com.fty.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fty.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
