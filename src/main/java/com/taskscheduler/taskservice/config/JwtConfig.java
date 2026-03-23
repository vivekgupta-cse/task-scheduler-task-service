package com.taskscheduler.taskservice.config;

import com.taskscheduler.taskservice.service.TaskService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {

    private static final Logger log = LoggerFactory.getLogger(JwtConfig.class);

    @Value("${jwt.secret:#{null}}")
    private String configuredSecret;

    private String activeSecret;

    @PostConstruct
    public void init() {
        if (configuredSecret == null || configuredSecret.isEmpty()) {
            log.error("jwt secret not available");
        } else {
            this.activeSecret = configuredSecret;
        }
    }

    public String getSecret() {
        return this.activeSecret;
    }
}