package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.entity.Trainee;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeServiceImplTest {

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private UserCredentialsGenerator userCredentialsGenerator;

    @InjectMocks
    private TraineeServiceImpl traineeService;

    @Test
    void createTraineeAssignsCredentials(){
        Trainee trainee = new Trainee();
        trainee.setId(1L);

        traineeService.createTrainee(trainee);

        verify(userCredentialsGenerator).assignCredentials(trainee);
        verify(traineeDao).add(trainee);
    }

    @Test
    void updateTraineeWhenMissing() {
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        when(traineeDao.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainee(trainee));

        verify(traineeDao, never()).update(any());
    }

    @Test
    void updateTraineeWhenPresent(){
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        when(traineeDao.findById(1L)).thenReturn(Optional.of(trainee));

        traineeService.updateTrainee(trainee);

        verify(traineeDao).update(trainee);
    }
    @Test
    void deleteTraineeWhenMissing() {
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        when(traineeDao.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> traineeService.deleteTrainee(trainee));

        verify(traineeDao, never()).delete(any());
    }

    @Test
    void deleteTraineeWhenPresent(){
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        when(traineeDao.findById(1L)).thenReturn(Optional.of(trainee));

        traineeService.deleteTrainee(trainee);

        verify(traineeDao).delete(trainee);
    }

    @Test
    void selectTraineeFromDao(){
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        when(traineeDao.findById(1L)).thenReturn(Optional.of(trainee));

        Optional<Trainee> result = traineeService.selectTrainee(1L);

        assertEquals(Optional.of(trainee), result);
    }
}
