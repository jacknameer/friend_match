package com.friend_match.project.utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.friend_match.project.service.interface1.TagService;
import com.friend_match.project.service.interface1.TeamService;

import lombok.extern.slf4j.Slf4j;
@Component
@Slf4j
public class CacheWarmUp implements CommandLineRunner {
    @Autowired
    private TagService tagService;
    @Autowired
    private TeamService teamService;
    @Override
    public void run(String... args){
        log.info("========== 开始缓存预热 ==========");

        // 预热标签列表
        tagService.getAllTags();
        log.info("标签列表预热完成");

        // 预热公开队伍列表
        teamService.listTeams();
        log.info("公开队伍列表预热完成");

        log.info("========== 缓存预热完成 ==========");
    }

}
