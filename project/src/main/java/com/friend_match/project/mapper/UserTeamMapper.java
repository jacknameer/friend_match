package com.friend_match.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.friend_match.project.entity.user_team;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户-队伍关系 Mapper 接口
 */
@Mapper
public interface UserTeamMapper extends BaseMapper<user_team> {
    @Delete("DELETE FROM user_team WHERE team_id = #{teamId}")
    int deleteByTeamId(@Param("teamId") Long teamId);
    @Delete("DELETE FROM user_team WHERE user_id = #{userId} AND team_id = #{teamId}")
    int deleteByUserIdAndTeamId(@Param("userId") Long userId, @Param("teamId") Long teamId);

}
