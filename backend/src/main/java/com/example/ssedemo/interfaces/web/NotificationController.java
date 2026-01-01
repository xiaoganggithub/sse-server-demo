package com.example.ssedemo.interfaces.web;

import com.example.ssedemo.domain.model.SseMessage;
import com.example.ssedemo.infrastructure.messaging.RedisMessagePublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class NotificationController {

    private final RedisMessagePublisher redisMessagePublisher;

    @PostMapping("/notify")
    public String notifyUser(@RequestBody Map<String, Object> body) {
        String userId = (String) body.get("userId");
        Object payload = body.get("payload");
        
        SseMessage message = SseMessage.builder()
                .type("NOTIFICATION")
                .targetUserId(userId)
                .payload(payload)
                .build();
                
        redisMessagePublisher.publish(message);
        return "Notification sent to Redis for user: " + userId;
    }

    @PostMapping("/broadcast")
    public String broadcast(@RequestBody Map<String, Object> body) {
        Object payload = body.get("payload");

        SseMessage message = SseMessage.builder()
                .type("BROADCAST")
                .payload(payload)
                .build();

        redisMessagePublisher.publish(message);
        return "Broadcast sent to Redis";
    }
}
