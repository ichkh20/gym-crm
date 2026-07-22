package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.User;
import com.example.exception.AuthenticationException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import com.example.metrics.GymMetrics;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeServiceImplTest {

    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;
    @Mock
    private UserCredentialsGenerator userCredentialsGenerator;
    @Mock
    private AuthenticationService authenticationService;
    @Mock
    private GymMetrics gymMetrics;
    @InjectMocks
    private TraineeServiceImpl service;

    private Trainee trainee(String firstName, String lastName, String username, boolean active) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUserName(username);
        user.setPassword("pass");
        user.setIsActive(active);
        Trainee trainee = new Trainee();
        trainee.setUser(user);
        return trainee;
    }

    @Test
    void createAssignsCredentialsAndPersists() {
        Trainee t = trainee("John", "Doe", null, false);

        Trainee result = service.createTrainee(t);

        verify(userCredentialsGenerator).assignCredentials(t.getUser());
        verify(traineeDao).create(t);
        assertSame(t, result);
    }

    @Test
    void createThrowsWhenFirstNameBlank() {
        Trainee t = trainee("", "Doe", null, false);
        assertThrows(IllegalArgumentException.class, () -> service.createTrainee(t));
    }

    @Test
    void getByUsernameAuthenticatesAndReturns() {
        Trainee t = trainee("John", "Doe", "John.Doe", true);
        when(traineeDao.findByUsername("John.Doe")).thenReturn(Optional.of(t));

        Trainee result = service.getTraineeByUsername("John.Doe", "pass");

        verify(authenticationService).authenticate("John.Doe", "pass");
        assertSame(t, result);
    }

    @Test
    void getByUsernameThrowsWhenAbsent() {
        when(traineeDao.findByUsername("Ghost.User")).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class,
                () -> service.getTraineeByUsername("Ghost.User", "pass"));
    }

    @Test
    void authFailureStopsBeforeDaoAccess() {
        doThrow(new AuthenticationException("bad")).when(authenticationService).authenticate("John.Doe", "wrong");
        assertThrows(AuthenticationException.class,
                () -> service.getTraineeByUsername("John.Doe", "wrong"));
        verify(traineeDao, never()).findByUsername(any());
    }

    @Test
    void updateCopiesFieldsOntoManagedTrainee() {
        Trainee existing = trainee("John", "Doe", "John.Doe", true);
        when(traineeDao.findByUsernameWithTrainers("John.Doe")).thenReturn(Optional.of(existing));

        Trainee updatedData = trainee("Johnny", "Doer", "ignored", false);
        updatedData.setAddress("New Street");

        Trainee result = service.updateTrainee("John.Doe", "pass", updatedData);

        assertEquals("Johnny", result.getUser().getFirstName());
        assertEquals("Doer", result.getUser().getLastName());
        assertEquals("New Street", result.getAddress());
    }

    @Test
    void changePasswordSetsNewPassword() {
        Trainee existing = trainee("John", "Doe", "John.Doe", true);
        when(traineeDao.findByUsername("John.Doe")).thenReturn(Optional.of(existing));

        service.changeTraineePassword("John.Doe", "pass", "newSecret");

        assertEquals("newSecret", existing.getUser().getPassword());
    }

    @Test
    void activateWhenInactiveSetsActive() {
        Trainee existing = trainee("John", "Doe", "John.Doe", false);
        when(traineeDao.findByUsername("John.Doe")).thenReturn(Optional.of(existing));

        service.activateTrainee("John.Doe", "pass");

        assertTrue(existing.getUser().getIsActive());
    }

    @Test
    void activateWhenAlreadyActiveThrows() {
        Trainee existing = trainee("John", "Doe", "John.Doe", true);
        when(traineeDao.findByUsername("John.Doe")).thenReturn(Optional.of(existing));

        assertThrows(IllegalStateException.class, () -> service.activateTrainee("John.Doe", "pass"));
    }

    @Test
    void deactivateWhenActiveSetsInactive() {
        Trainee existing = trainee("John", "Doe", "John.Doe", true);
        when(traineeDao.findByUsername("John.Doe")).thenReturn(Optional.of(existing));

        service.deactivateTrainee("John.Doe", "pass");

        assertFalse(existing.getUser().getIsActive());
    }

    @Test
    void deleteLoadsAndDeletes() {
        Trainee existing = trainee("John", "Doe", "John.Doe", true);
        when(traineeDao.findByUsername("John.Doe")).thenReturn(Optional.of(existing));

        service.deleteTrainee("John.Doe", "pass");

        verify(traineeDao).delete(existing);
    }

    @Test
    void updateTrainerListReplacesRoster() {
        Trainee existing = trainee("John", "Doe", "John.Doe", true);
        Trainer trainer = new Trainer();
        trainer.setUser(new User());
        trainer.getUser().setUserName("Anna.Smith");
        when(traineeDao.findByUsername("John.Doe")).thenReturn(Optional.of(existing));
        when(trainerDao.findByUsername("Anna.Smith")).thenReturn(Optional.of(trainer));

        Trainee result = service.updateTrainerList("John.Doe", "pass", List.of("Anna.Smith"));

        assertTrue(result.getTrainers().contains(trainer));
    }

    @Test
    void getUnassignedTrainersDelegatesToDao() {
        Trainer trainer = new Trainer();
        when(trainerDao.findUnassignedByTraineeUsername("John.Doe")).thenReturn(List.of(trainer));

        List<Trainer> result = service.getUnassignedTrainers("John.Doe", "pass");

        verify(authenticationService).authenticate("John.Doe", "pass");
        assertEquals(1, result.size());
    }

    @Test
    void getProfileFetchesTrainee() {
        Trainee t = trainee("John", "Doe", "John.Doe", true);
        when(traineeDao.findByUsernameWithTrainers("John.Doe")).thenReturn(Optional.of(t));

        Trainee result = service.getTraineeProfile("John.Doe", "pass");

        verify(authenticationService).authenticate("John.Doe", "pass");
        assertSame(t, result);
    }

    @Test
    void createThrowsWhenNameExistsAsTrainer() {
        Trainee t = trainee("John", "Doe", null, false);
        when(trainerDao.existsByFirstAndLastName("John", "Doe")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.createTrainee(t));
    }
}
