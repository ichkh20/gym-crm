package com.example.workloadmicroservice.repository;

import com.example.workloadmicroservice.entity.TrainerWorkload;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WorkloadRepository {

    private final ConcurrentHashMap<String, TrainerWorkload> store = new ConcurrentHashMap<>();

    public TrainerWorkload findOrCreate(String username) {
        return store.computeIfAbsent(username,
                u -> new TrainerWorkload(u, null, null, false, new HashMap<>()));
    }

    public Optional<TrainerWorkload> findByUsername(String username) {
        return Optional.ofNullable(store.get(username));
    }
}
