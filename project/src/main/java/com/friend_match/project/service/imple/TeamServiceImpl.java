package com.friend_match.project.service.imple;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.friend_match.project.service.interface1.TeamService;
import com.friend_match.project.mapper.TeamMapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.friend_match.project.entity.team;
import com.friend_match.project.entity.user_team;
import com.friend_match.project.mapper.UserTeamMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;


@Service
public class TeamServiceImpl implements TeamService {
    @Autowired
    private TeamMapper teamMapper;
    @Autowired
    private UserTeamMapper userTeamMapper;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String PUBLIC_TEAMS_KEY = "teams:public";  // 公开队伍
    private static final String USER_CREATE_TEAMS = "teams:create:"; // 用户创建的
    private static final String USER_JOIN_TEAMS = "teams:join:";    // 用户加入的
    private static final long CACHE_EXPIRE = 1800; // 30分钟

    @Autowired
    private RedissonClient redissonClient;


    //创建队伍
    @Override
    public Long createTeam(team team, Long userId) {
        if(team==null||userId==null){
            return null;
        }
        if(team.getName()==null||team.getName().isEmpty()||team.getName().length()>20){
            return null;
        }
         if (team.getMaxNum() == null || team.getMaxNum() < 1 || team.getMaxNum() > 20) {
        return null;  // 人数限制 1-20
        }
        // 如果是加密队伍，密码不能为空
        if (team.getStatus() != null && team.getStatus() == 2) {
            if (team.getPassword() == null || team.getPassword().isEmpty()) {
                return null;
            }
        }
        
        team.setUserId(userId);
        int result= teamMapper.insert(team);
        if(result<=0){
            return null;
        }
        user_team userTeam=new user_team();
        userTeam.setTeamId(team.getId());
        userTeam.setUserId(userId);
        userTeamMapper.insert(userTeam);

        // 清除缓存
        redisTemplate.delete(PUBLIC_TEAMS_KEY);
        return team.getId();
       
        
    }
    
    //获取所有公开队伍
    @Override
    public List<team> listTeams() {
        redisTemplate.delete(PUBLIC_TEAMS_KEY);

        String cacheKey=PUBLIC_TEAMS_KEY;
        List<team> cached=(List<team>) redisTemplate.opsForValue().get(cacheKey);
        if(cached!=null){
            return cached;
        }
        QueryWrapper<team> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("status", 0);
        List<team> teams = teamMapper.selectList(queryWrapper);

         // ========== 新增：计算每个队伍的成员数 ==========
        for (team t : teams) {
            QueryWrapper<user_team> countWrapper = new QueryWrapper<>();
            countWrapper.eq("team_id", t.getId());
            Long count = userTeamMapper.selectCount(countWrapper);
            t.setMemberCount(count.intValue());
        }
    // ========== 新增结束 ==========

        redisTemplate.opsForValue().set(PUBLIC_TEAMS_KEY, teams, CACHE_EXPIRE, TimeUnit.SECONDS);


        return teams;
    }

    // 加入队伍
    @Override
    public boolean joinTeam(Long teamId, Long userId, String password) {
        RLock lock = redissonClient.getLock("team:join:" + teamId);
        // 幂等性检查 Key：用户ID + 队伍ID
        String idempotentKey = "join:team:" + userId + ":" + teamId;
        // 如果 3 秒内重复请求，直接返回（防连续点击）
        Boolean isFirstRequest = redisTemplate.opsForValue()
                .setIfAbsent(idempotentKey, "1", 3, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(isFirstRequest)) {
            // 不是第一次请求，说明是重复提交
            throw new RuntimeException("请勿重复提交");
        }

        try {
            // 尝试获取锁（等待5秒，自动释放30秒）
            if (lock.tryLock(5, 30, TimeUnit.SECONDS)) {
                try {
                    // ===== 业务逻辑开始 =====
                    if (teamId == null || userId == null) {
                        return false;
                    }
                    team team = teamMapper.selectById(teamId);
                    if (team == null) {
                        return false;
                    }
                    if (team.getStatus() == 1) {
                        return false;
                    }
                    if (team.getStatus() == 2) {
                        if (password == null || !password.equals(team.getPassword())) {
                            return false;
                        }
                    }

                    // 检查队伍是否已满
                    QueryWrapper<user_team> countQueryWrapper = new QueryWrapper<>();
                    countQueryWrapper.eq("team_id", teamId);
                    Long count = userTeamMapper.selectCount(countQueryWrapper);
                    if (count >= team.getMaxNum()) {
                        return false;
                    }

                    // 检查是否已加入
                    QueryWrapper<user_team> userTeamQueryWrapper = new QueryWrapper<>();
                    userTeamQueryWrapper.eq("team_id", teamId);
                    userTeamQueryWrapper.eq("user_id", userId);
                    user_team userTeam11 = userTeamMapper.selectOne(userTeamQueryWrapper);
                    if (userTeam11 != null) {
                        return false;
                    }

                    // 加入队伍
                    user_team userTeam = new user_team();
                    userTeam.setTeamId(teamId);
                    userTeam.setUserId(userId);
                    userTeamMapper.insert(userTeam);
                    

                    // 清除缓存
                    redisTemplate.delete(PUBLIC_TEAMS_KEY);
                    return true;
                    // ===== 业务逻辑结束 =====

                } finally {
                    // 释放锁
                    lock.unlock();
                }
            } else {
                // 获取锁失败
                return false;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
    //退出队伍
    @Override
    public boolean quitTeam(Long teamId, Long userId) {
        if(teamId==null||userId==null){
            return false;
        }
        team team=teamMapper.selectById(teamId);
        if(team==null){
            return false;

        }
        if(team.getUserId().equals(userId)){
            return false;
        }
        QueryWrapper<user_team> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("team_id", teamId);
        queryWrapper.eq("user_id", userId);
        user_team userTeam=userTeamMapper.selectOne(queryWrapper);
        if(userTeam==null){
            return false;
        }
        // userTeamMapper.delete(queryWrapper);
        userTeamMapper.deleteByUserIdAndTeamId(userId, teamId);

        redisTemplate.delete(PUBLIC_TEAMS_KEY);
        return true;
    }
    //删除队伍
    @Override
    public boolean deleteTeam(Long teamId, Long userId) {
        if (teamId == null || userId == null) {
            return false;
        }
        team team = teamMapper.selectById(teamId);
        if (team == null) {
            return false;

        }
        if(!team.getUserId().equals(userId)){
            return false;
        }
        QueryWrapper<user_team> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("team_id", teamId);
        userTeamMapper.delete(queryWrapper);
        teamMapper.deleteById(teamId);
        userTeamMapper.deleteByTeamId(teamId);
        redisTemplate.delete(PUBLIC_TEAMS_KEY);
        return true;
        
       
    }
    //获取我创建的队伍
    @Override
public List<team> getMyCreateTeams(Long userId) {
    if (userId == null) {
        return null;
    }
    QueryWrapper<team> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq("user_id", userId);
    List<team> teams = teamMapper.selectList(queryWrapper);
    
    // ========== 新增：计算成员数 ==========
    for (team t : teams) {
        QueryWrapper<user_team> countWrapper = new QueryWrapper<>();
        countWrapper.eq("team_id", t.getId());
        Long count = userTeamMapper.selectCount(countWrapper);
        t.setMemberCount(count.intValue());
    }
    // ========== 新增结束 ==========
    
    return teams;
}
    //获取我加入的队伍
    @Override
public List<team> getMyJoinTeams(Long userId) {
    if (userId == null) {
        return null;
    }
    QueryWrapper<user_team> queryuserteamjoin = new QueryWrapper<>();
    queryuserteamjoin.eq("user_id", userId);
    List<user_team> userTeams = userTeamMapper.selectList(queryuserteamjoin);
    if (userTeams == null || userTeams.isEmpty()) {
        return null;
    }
    List<Long> teamIds = new ArrayList<>();
    for (user_team userTeam : userTeams) {
        teamIds.add(userTeam.getTeamId());
    }
    QueryWrapper<team> queryWrapper = new QueryWrapper<>();
    queryWrapper.in("id", teamIds);
    List<team> teams = teamMapper.selectList(queryWrapper);
    
    // ========== 新增：计算成员数 ==========
    for (team t : teams) {
        QueryWrapper<user_team> countWrapper = new QueryWrapper<>();
        countWrapper.eq("team_id", t.getId());
        Long count = userTeamMapper.selectCount(countWrapper);
        t.setMemberCount(count.intValue());
    }
    // ========== 新增结束 ==========
    
    return teams;
}
    

}
