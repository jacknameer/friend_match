package com.friend_match.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.friend_match.project.entity.user_tag;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

/**
 * 用户-标签关系 Mapper 接口
 */
@Mapper
public interface UserTagMapper extends BaseMapper<user_tag> {
    @Delete("DELETE FROM user_tag WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

}
