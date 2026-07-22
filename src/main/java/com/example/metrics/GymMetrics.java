package com.example.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class GymMetrics {

    private final Counter traineeRegistrations;
    private final Counter trainerRegistrations;
    private final Counter trainingsAdded;

    public GymMetrics(MeterRegistry registry) {
        this.traineeRegistrations = Counter.builder("gym.registrations")
                .tag("type", "trainee")
                .description("Number of trainee registrations")
                .register(registry);
        this.trainerRegistrations = Counter.builder("gym.registrations")
                .tag("type", "trainer")
                .description("Number of trainer registrations")
                .register(registry);
        this.trainingsAdded = Counter.builder("gym.trainings.added")
                .description("Number of trainings added")
                .register(registry);
    }

    public void traineeRegistered() {
        traineeRegistrations.increment();
    }

    public void trainerRegistered() {
        trainerRegistrations.increment();
    }

    public void trainingAdded() {
        trainingsAdded.increment();
    }
}
