package com.friend_match.project.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true) // 忽略未知字段
public class GithubUserInfo {
    private String id;
    private String login;
    private String name;
    private String avatar_url;
    private String email;
    private String company;
    private String blog;
    private String location;
    private String bio;
    private String public_repos;
    private String public_gists;
    private String followers;
    private String following;
    private String created_at;
    private String updated_at;

}
