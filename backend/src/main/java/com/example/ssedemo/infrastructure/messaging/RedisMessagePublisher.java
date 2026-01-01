package com.example.ssedemo.infrastructure.messaging;

import com.example.ssedemo.infrastructure.config.RedisConfig;
import com.example.ssedemo.domain.model.SseMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisMessagePublisher {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void publish(SseMessage message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            // Assuming RedisConfig is still in the old location, we might need to move or import it correctly.
            // For now, let's assume it's visible or we fix the package import. 
            // In a strict refactor I should move RedisConfig too. I'll do that in the next step.
            redisTemplate.convertAndSend("sse-notifications", json);
            log.info("Published message to Redis: {}", json);
        } catch (JsonProcessingException e) {
            log.error("Error serializing message", e);
        }
    }
}
