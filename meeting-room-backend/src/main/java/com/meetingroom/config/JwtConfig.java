package com.meetingroom.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtConfig {
    private String secret = "meeting-room-booking-secret-key-2024-spring-boot-jwt-security";
    private long expiration = 86400000;
}