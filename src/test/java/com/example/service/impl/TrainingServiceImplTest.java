package com.example.service.impl;

import com.example.dao.TrainingDao;
import com.example.entity.Training;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {

    @Mock
    private TrainingDao trainingDao;

    @InjectMocks
    private TrainingServiceImpl trainingService;

    @Test
    void createTrainingPersists(){
        Training training = new Training();
        training.setId(1L);

        trainingService.createTraining(training);

        verify(trainingDao).add(training);
    }

    @Test
    void selectTrainingFromDao(){
        Training training = new Training();
        training.setId(1L);
        when(trainingDao.findById(1L)).thenReturn(Optional.of(training));

        Optional<Training> result = trainingService.selectTraining(1L);

        assertEquals(Optional.of(training), result);
    }
}
