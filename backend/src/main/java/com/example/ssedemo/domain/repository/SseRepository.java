package com.example.ssedemo.domain.repository;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface SseRepository {
    void save(String userId, SseEmitter emitter);
    void remove(String userId);
    SseEmitter find(String userId);
    int count();
    void forEach(java.util.function.BiConsumer<String, SseEmitter> action);
}
