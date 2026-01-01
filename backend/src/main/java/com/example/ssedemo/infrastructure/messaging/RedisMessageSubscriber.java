package com.example.ssedemo.infrastructure.messaging;

import com.example.ssedemo.domain.model.SseMessage;
import com.example.ssedemo.domain.service.SseDomainService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
public class RedisMessageSubscriber {

    private final SseDomainService sseDomainService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void onMessage(String message, String channel) {
        log.debug("Received message from Redis topic {}: {}", channel, message);
        try {
            SseMessage msg = objectMapper.readValue(message, SseMessage.class);

            if (msg.getTargetUserId() == null) {
                // Broadcast if no specific target user
                sseDomainService.broadcast(msg);
            } else {
                sseDomainService.sendMessage(msg.getTargetUserId(), msg);
            }

        } catch (IOException e) {
            log.error("Failed to parse message from Redis", e);
        }
    }
}
