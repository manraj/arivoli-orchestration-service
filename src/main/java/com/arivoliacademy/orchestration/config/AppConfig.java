package com.arivoliacademy.orchestration.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({CorsProperties.class, SessionProperties.class, OrchestrationDebugProperties.class})
public class AppConfig {
}
