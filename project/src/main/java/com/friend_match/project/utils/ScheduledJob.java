package com.friend_match.project.utils;

import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.friend_match.project.entity.team;
import com.friend_match.project.mapper.TeamMapper;
import com.friend_match.project.mapper.UserTeamMapper;
import com.friend_match.project.service.interface1.TagService;
import com.friend_match.project.service.interface1.TeamService;
 

@Slf4j
@Component
public class ScheduledJob {
    @Autowired
    private TagService tagService;
    
    @Autowired
    private TeamService teamService;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private TeamMapper teamMapper;
    @Autowired
    private UserTeamMapper userTeamMapper;

    /**
     * 定时缓存预热 - 每天凌晨 2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cacheWarmUp() {
        log.info("=== 定时缓存预热开始 ===");
        
        // 清除旧缓存
        redisTemplate.delete("tags:all");
        redisTemplate.delete("teams:public");
        
        // 重新加载
        tagService.getAllTags();
        teamService.listTeams();
        
        log.info("=== 定时缓存预热完成 ===");
    }

    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanExpiredData() {
        log.info("=== 清理过期数据开始 ===");
         // 1. 清理已删除的队伍关联数据
    // （如果队伍被逻辑删除，清理其在 user_team 中的残留记录）
        QueryWrapper<team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("deleted", 1);  // 已删除的队伍
        List<team> deletedTeams = teamMapper.selectList(teamQueryWrapper);
    
        for (team t : deletedTeams) {
        // 删除该队伍的所有成员关系
        userTeamMapper.deleteByTeamId(t.getId());
        log.info("清理队伍 {} 的关联数据", t.getId());
        }

        log.info("=== 清理过期数据完成，共清理 {} 个队伍 ===", deletedTeams.size());
    }
    
    
}
