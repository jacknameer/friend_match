package com.friend_match.project.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import com.friend_match.project.service.interface1.TeamService;
import com.friend_match.project.entity.team;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.friend_match.project.utils.JwtUtils;
import java.util.List;
import java.util.Map;


import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import com.friend_match.project.utils.Result;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "队伍管理")
@RestController
@RequestMapping("api/team")

public class TeamController {
    @Autowired
    private TeamService teamService;



    @PostMapping("/creat_team")
    public Result<Long> createTeam(@RequestBody team team, @CookieValue(value = "token", required = false) String token) {
        if (token == null) {
            return Result.error("未登录");
        }
        Long userId = JwtUtils.getUserIdFromToken(token);
        if(userId==null){
            return Result.error("用户未登录");
        }
        Long teamId=teamService.createTeam(team, userId);
        if(teamId==null){
            return Result.error("创建队伍失败");
        }
        return Result.success(teamId);
    }


    @GetMapping("/get_open_team_list")
    public Result<List<team>> getOpenTeamList() {
        return Result.success(teamService.listTeams());
        
    }

   @PostMapping("/join_team")
public Result<Boolean> joinTeam(@RequestBody Map<String, Object> params, 
                                @CookieValue(value = "token", required = false) String token) {
    System.out.println("收到的参数: " + params);
    
    if (token == null) {
        return Result.error("未登录");
    }
    Long userId = JwtUtils.getUserIdFromToken(token);
    if (userId == null) {
        return Result.error("用户未登录");
    }
    
    // 安全地获取 teamId
    Object teamIdObj = params.get("teamId");
    if (teamIdObj == null) {
        return Result.error("缺少 teamId");
    }
    Long teamId = Long.parseLong(teamIdObj.toString());
    
    // 安全地获取 password（可选）
    Object passwordObj = params.get("password");
    String password = passwordObj != null ? passwordObj.toString() : null;
    // redisTemplate.delete("public_teams");  // 或者你的 PUBLIC_TEAMS_KEY 的值
    return Result.success(teamService.joinTeam(teamId, userId, password));
}

    @PostMapping("/quit_team")
    public Result<Boolean> quitTeam(@RequestBody Map<String, Object> params,  @CookieValue(value = "token", required = false) String token) {
        if (token == null) {
            return Result.error("用户未登录");
        }
        Long userId = JwtUtils.getUserIdFromToken(token);
        if (userId == null) {
            return Result.error("用户未登录");
        }
        
        Object teamIdObj = params.get("teamId");
        if (teamIdObj == null) {
            return Result.error("缺少 teamId");
        }
        Long teamId = Long.parseLong(teamIdObj.toString());
        return Result.success(teamService.quitTeam(teamId, userId));
    }

    @PostMapping("/delete_team")
public Result<Boolean> deleteTeam(@RequestBody Map<String, Object> params, 
                                  @CookieValue(value = "token", required = false) String token) {
    if (token == null) {
        return Result.error("未登录");
    }
    Long userId = JwtUtils.getUserIdFromToken(token);
    if (userId == null) {
        return Result.error("用户未登录");
    }
    
    Object teamIdObj = params.get("teamId");
    if (teamIdObj == null) {
        return Result.error("缺少 teamId");
    }
    Long teamId = Long.parseLong(teamIdObj.toString());
    
    return Result.success(teamService.deleteTeam(teamId, userId));
}

    @GetMapping("/get_my_create_teams")
    public Result<List<team>> getMyCreateTeams(@CookieValue(value = "token", required = false) String token) {
        Long userId = JwtUtils.getUserIdFromToken(token);
        return Result.success(teamService.getMyCreateTeams(userId));
    }

    @GetMapping("/get_my_join_teams")
    public Result<List<team>> getMyJoinTeams(@CookieValue(value = "token", required = false) String token) {
        Long userId = JwtUtils.getUserIdFromToken(token);
        return Result.success(teamService.getMyJoinTeams(userId));
    }


}
