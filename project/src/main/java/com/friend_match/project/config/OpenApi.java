package com.friend_match.project.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;

import org.springframework.context.annotation.Bean;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApi {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("伙伴匹配系统 API")
                        .version("1.0")
                        .description("用户、标签、队伍管理接口")
                        .contact(new Contact()
                                .name("开发者")
                                .email("xin676231@gmail.com")));
    }


}
