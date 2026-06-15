package com.eduquest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@ConfigurationPropertiesScan("com.eduquest.config") // 关键：扫描配置类包
public class EduQuestApplication {
    public static void main(String[] args) {
        SpringApplication.run(EduQuestApplication.class, args);
    }
}