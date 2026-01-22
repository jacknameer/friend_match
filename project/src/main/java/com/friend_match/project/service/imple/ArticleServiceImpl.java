package com.friend_match.project.service.imple;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.friend_match.project.dto.ArticleRequest;
import com.friend_match.project.entity.article;
import com.friend_match.project.mapper.ArticleMapper;
import com.friend_match.project.service.interface1.ArticleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, article> implements ArticleService {

    @Override
    public Long publishArticle(ArticleRequest request, Long currentUserId) {
    article newArticle = new article();
    newArticle.setTitle(request.getTitle());
    newArticle.setContent(request.getContent());
    newArticle.setCoverImg(request.getCoverImg());
    
    // 【添加这行】保存标签 (tags)
    newArticle.setTags(request.getTags());
    
    // 设置作者
    newArticle.setAuthorId(currentUserId);
    // 设置归属
    Integer type = request.getOwnerType();
    
    // 如果前端没传 ownerType，默认为个人文章 (1)
    if (type == null) {
        type = 1;
    }
    newArticle.setOwnerType(type);
    if (type == 1) {
        // 个人文章：Owner 就是我自己
        newArticle.setOwnerId(currentUserId);
    } else if (type == 2) {
        // 队伍文章：Owner 是队伍ID
        if (request.getTeamId() == null) {
            throw new IllegalArgumentException("必须指定队伍ID才能发布团队文章");
        }
        // TODO: 建议校验：QueryWrapper查TeamMember表，确认 currentUserId 是否加入了 teamId
        newArticle.setOwnerId(request.getTeamId());
    }
    newArticle.setStatus(1); // 1-已发布
    newArticle.setViewCount(0);
    newArticle.setLikeCount(0);
    newArticle.setDeleted(0); // 建议加上，防止默认为null
    
    this.save(newArticle);
    return newArticle.getId();
}
    @Override
    public List<article> getArticleList(Integer ownerType, Long ownerId) {
        QueryWrapper<article> queryWrapper = new QueryWrapper<>();
        if (ownerType != null) {
            queryWrapper.eq("owner_type", ownerType);
        }
        if (ownerId != null) {
            queryWrapper.eq("owner_id", ownerId);
        }
        queryWrapper.orderByDesc("create_time");
        return this.list(queryWrapper);
    }
}
