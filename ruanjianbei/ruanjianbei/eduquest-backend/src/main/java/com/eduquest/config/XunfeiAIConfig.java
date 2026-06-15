package com.eduquest.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "xunfei.ai")
public class XunfeiAIConfig {

    private String appId;
    private String apiKey;
    private String apiSecret;
    private String baseUrl = "https://spark-api.xf-yun.com/v3.5/chat";
    private Integer maxTokens = 4096;
    private Double temperature = 0.7;

    // 星辰Agent必须的flowId
    private String flowId;
}