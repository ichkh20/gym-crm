package com.example.metrics;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GymMetricsTest {

    @Test
    void countersIncrement() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        GymMetrics metrics = new GymMetrics(registry);

        metrics.traineeRegistered();
        metrics.trainerRegistered();
        metrics.trainingAdded();

        assertEquals(1.0, registry.get("gym.registrations").tag("type", "trainee").counter().count());
        assertEquals(1.0, registry.get("gym.registrations").tag("type", "trainer").counter().count());
        assertEquals(1.0, registry.get("gym.trainings.added").counter().count());
    }
}
