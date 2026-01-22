package com.friend_match.project.dto;

import lombok.Data;

@Data
public class ArticleRequest {
    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 归属类型：1-个人，2-队伍
     * 如果不传，默认认为是 1-个人
     */
    private Integer ownerType;

    /**
     * 归属ID（如果是个人，后端会自动填当前用户ID；如果是队伍，前端必传队伍ID）
     */
    private Long teamId; 

    /**
     * 封面图片
     */
    /**
     * 封面图片
     */
    private String coverImg;

    /**
     * 文章标签列表 (JSON字符串)
     */
    private String tags;
   
}
