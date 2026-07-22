package com.example.health;

import com.example.entity.TrainingType;
import com.example.service.impl.TrainingTypeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.health.contributor.Status;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingTypesHealthIndicatorTest {

    @Mock
    private TrainingTypeService trainingTypeService;
    @InjectMocks
    private TrainingTypesHealthIndicator indicator;

    @Test
    void upWhenTypesPresent() {
        when(trainingTypeService.getAll()).thenReturn(List.of(new TrainingType(), new TrainingType()));
        assertEquals(Status.UP, indicator.health().getStatus());
    }

    @Test
    void downWhenNoTypes() {
        when(trainingTypeService.getAll()).thenReturn(List.of());
        assertEquals(Status.DOWN, indicator.health().getStatus());
    }
}
