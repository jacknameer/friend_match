package com.friend_match.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.friend_match.project.entity.user;

import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper 接口
 */
@Mapper
public interface UserMapper extends BaseMapper<user> {

}
