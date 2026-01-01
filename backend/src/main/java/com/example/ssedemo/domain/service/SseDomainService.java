package com.example.ssedemo.domain.service;

import com.example.ssedemo.domain.model.SseMessage;
import com.example.ssedemo.domain.repository.SseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@Service
@Slf4j
@RequiredArgsConstructor
public class SseDomainService {

    private final SseRepository sseRepository;

    public SseEmitter createConnection(String userId) {
        sseRepository.remove(userId);

        // 30 min timeout
        SseEmitter emitter = new SseEmitter(1800000L);

        emitter.onCompletion(() -> {
            log.info("Connection completed for user: {}", userId);
            sseRepository.remove(userId);
        });

        emitter.onTimeout(() -> {
            log.info("Connection timeout for user: {}", userId);
            emitter.complete();
            sseRepository.remove(userId);
        });

        emitter.onError((e) -> {
            log.error("Connection error for user: {}", userId, e);
            emitter.completeWithError(e);
            sseRepository.remove(userId);
        });

        sseRepository.save(userId, emitter);
        log.info("User connected: {}", userId);
        return emitter;
    }

    public void sendMessage(String userId, SseMessage message) {
        SseEmitter emitter = sseRepository.find(userId);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event().data(message));
            } catch (IOException e) {
                log.error("Error sending message to user: {}", userId, e);
                sseRepository.remove(userId);
            }
        }
    }

    public void broadcast(SseMessage message) {
        sseRepository.forEach((userId, emitter) -> {
            try {
                emitter.send(SseEmitter.event().data(message));
            } catch (IOException e) {
                log.error("Error broadcasting to user: {}", userId, e);
                sseRepository.remove(userId);
            }
        });
    }
}
