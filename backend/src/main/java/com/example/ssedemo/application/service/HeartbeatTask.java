package com.example.ssedemo.application.service;

import com.example.ssedemo.domain.model.SseMessage;
import com.example.ssedemo.domain.service.SseDomainService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class HeartbeatTask {

    private final ScheduledExecutorService heartbeatScheduledExecutor;
    private final SseDomainService sseDomainService;

    @PostConstruct
    public void init() {
        heartbeatScheduledExecutor.scheduleAtFixedRate(this::sendHeartbeat, 0, 10, TimeUnit.SECONDS);
    }

    private void sendHeartbeat() {
        sseDomainService.broadcast(SseMessage.builder()
                .type("HEARTBEAT")
                .payload(System.currentTimeMillis())
                .build());
    }
}
