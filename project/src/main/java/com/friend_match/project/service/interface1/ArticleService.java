package com.friend_match.project.service.interface1;

import com.friend_match.project.dto.ArticleRequest;
import com.friend_match.project.entity.article;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 文章服务接口
 */
public interface ArticleService extends IService<article> {

    /**
     * 发布文章
     * @param request 请求参数
     * @param currentUserId 当前操作用户ID
     * @return 发布成功的文章ID
     */
    Long publishArticle(ArticleRequest request, Long currentUserId);

    /**
     * 获取文章列表
     * @param ownerType 归属类型
     * @param ownerId 归属ID (用户ID或队伍ID)
     * @return 文章列表
     */
    List<article> getArticleList(Integer ownerType, Long ownerId);
}
