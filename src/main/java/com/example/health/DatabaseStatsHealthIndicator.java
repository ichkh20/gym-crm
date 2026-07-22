package com.example.health;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DatabaseStatsHealthIndicator implements HealthIndicator {

    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;

    @Override
    @Transactional(readOnly = true)
    public Health health() {
        try {
            return Health.up()
                    .withDetail("trainees", traineeDao.count())
                    .withDetail("trainers", trainerDao.count())
                    .build();
        } catch (Exception ex) {
            return Health.down(ex).build();
        }
    }
}
