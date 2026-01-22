package com.friend_match.project.service.interface1;

import java.util.List;
import com.friend_match.project.entity.team;

public interface TeamService {

    // 创建队伍
    Long createTeam(team team, Long userId);

    // 获取队伍列表（公开的）
    List<team> listTeams();

    // 加入队伍
    boolean joinTeam(Long teamId, Long userId, String password);

    // 退出队伍
    boolean quitTeam(Long teamId, Long userId);

    // 解散队伍（队长才能操作）
    boolean deleteTeam(Long teamId, Long userId);

    // 获取我创建的队伍
    List<team> getMyCreateTeams(Long userId);

    // 获取我加入的队伍
    List<team> getMyJoinTeams(Long userId);
}