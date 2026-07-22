package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import com.example.dao.TrainingDao;
import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import com.example.entity.TrainingType;
import com.example.entity.User;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import com.example.metrics.GymMetrics;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {

    @Mock
    private TrainingDao trainingDao;
    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;
    @Mock
    private AuthenticationService authenticationService;
    @Mock
    private GymMetrics gymMetrics;
    @InjectMocks
    private TrainingServiceImpl service;

    private Trainee trainee(String username) {
        User user = new User();
        user.setUserName(username);
        Trainee trainee = new Trainee();
        trainee.setUser(user);
        return trainee;
    }

    private Trainer trainerWithSpecialization(String username, TrainingType type) {
        User user = new User();
        user.setUserName(username);
        Trainer trainer = new Trainer();
        trainer.setUser(user);
        trainer.setSpecialization(type);
        return trainer;
    }

    @Test
    void addTrainingLinksPartiesAndSnapshotsType() {
        Trainee trainee = trainee("John.Doe");
        TrainingType cardio = new TrainingType();
        cardio.setTypeName("Cardio");
        Trainer trainer = trainerWithSpecialization("Anna.Smith", cardio);

        when(traineeDao.findByUsername("John.Doe")).thenReturn(Optional.of(trainee));
        when(trainerDao.findByUsername("Anna.Smith")).thenReturn(Optional.of(trainer));

        Training result = service.addTraining("John.Doe", "pass", "Anna.Smith",
                "Morning", LocalDate.of(2026, 1, 1), 60L);

        verify(authenticationService).authenticate("John.Doe", "pass");
        verify(trainingDao).create(any(Training.class));
        assertSame(trainee, result.getTrainee());
        assertSame(trainer, result.getTrainer());
        assertSame(cardio, result.getType());
        assertEquals(60L, result.getDuration());
    }

    @Test
    void addTrainingThrowsWhenTraineeAbsent() {
        when(traineeDao.findByUsername("Ghost.User")).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.addTraining(
                "Ghost.User", "pass", "Anna.Smith", "Morning", LocalDate.now(), 60L));
    }

    @Test
    void addTrainingThrowsWhenNameBlank() {
        assertThrows(IllegalArgumentException.class, () -> service.addTraining(
                "John.Doe", "pass", "Anna.Smith", "", LocalDate.now(), 60L));
    }

    @Test
    void getTraineeTrainingsAuthenticatesAndDelegates() {
        when(trainingDao.findTraineeTrainings("John.Doe", null, null, null, null))
                .thenReturn(List.of(new Training()));

        List<Training> result = service.getTraineeTrainings("John.Doe", "pass", null, null, null, null);

        verify(authenticationService).authenticate("John.Doe", "pass");
        assertEquals(1, result.size());
    }

    @Test
    void getTrainerTrainingsAuthenticatesAndDelegates() {
        when(trainingDao.findTrainerTrainings("Anna.Smith", null, null, null))
                .thenReturn(List.of(new Training(), new Training()));

        List<Training> result = service.getTrainerTrainings("Anna.Smith", "pass", null, null, null);

        verify(authenticationService).authenticate("Anna.Smith", "pass");
        assertEquals(2, result.size());
    }
}
