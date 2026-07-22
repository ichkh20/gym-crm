package com.example.health;

import com.example.service.impl.TrainingTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TrainingTypesHealthIndicator implements HealthIndicator {

    private final TrainingTypeService trainingTypeService;

    @Override
    public Health health() {
        try {
            int count = trainingTypeService.getAll().size();
            if (count == 0) {
                return Health.down()
                        .withDetail("reason", "No training types configured")
                        .build();
            }
            return Health.up()
                    .withDetail("trainingTypesCount", count)
                    .build();
        } catch (Exception ex) {
            return Health.down(ex).build();
        }
    }
}
