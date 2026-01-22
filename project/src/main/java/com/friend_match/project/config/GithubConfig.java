package com.friend_match.project.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import lombok.Data;

@ConfigurationProperties(prefix = "github")
@Component
@Data
public class GithubConfig {
    private String clientId;
    private String clientSecret;
    private String redirectUri;
}
