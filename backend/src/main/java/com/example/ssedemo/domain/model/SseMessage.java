package com.example.ssedemo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SseMessage implements Serializable {
    @Builder.Default
    private String id = UUID.randomUUID().toString();
    
    private String conversationId; // Optional: for grouping messages
    private String type; // e.g., "HEARTBEAT", "NOTIFICATION", "SYSTEM"
    private String targetUserId; // null for broadcast
    private Object payload;
    
    @Builder.Default
    private long timestamp = System.currentTimeMillis();
}
