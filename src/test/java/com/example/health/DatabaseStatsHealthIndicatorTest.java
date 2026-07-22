package com.example.health;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatabaseStatsHealthIndicatorTest {

    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;
    @InjectMocks
    private DatabaseStatsHealthIndicator indicator;

    @Test
    void reportsTraineeAndTrainerCounts() {
        when(traineeDao.count()).thenReturn(5L);
        when(trainerDao.count()).thenReturn(3L);

        Health health = indicator.health();

        assertEquals(Status.UP, health.getStatus());
        assertEquals(5L, health.getDetails().get("trainees"));
        assertEquals(3L, health.getDetails().get("trainers"));
    }
}
