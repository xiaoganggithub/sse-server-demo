package com.example.ssedemo.infrastructure.persistence;

import com.example.ssedemo.domain.repository.SseRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

@Repository
public class InMemorySseRepository implements SseRepository {

    private final Map<String, SseEmitter> emitterMap = new ConcurrentHashMap<>();

    @Override
    public void save(String userId, SseEmitter emitter) {
        emitterMap.put(userId, emitter);
    }

    @Override
    public void remove(String userId) {
        emitterMap.remove(userId);
    }

    @Override
    public SseEmitter find(String userId) {
        return emitterMap.get(userId);
    }

    @Override
    public int count() {
        return emitterMap.size();
    }

    @Override
    public void forEach(BiConsumer<String, SseEmitter> action) {
        emitterMap.forEach(action);
    }
}
