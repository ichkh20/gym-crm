package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import com.example.entity.Trainer;
import com.example.entity.TrainingType;
import com.example.entity.User;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import com.example.metrics.GymMetrics;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {

    @Mock
    private TrainerDao trainerDao;
    @Mock
    private TraineeDao traineeDao;
    @Mock
    private UserCredentialsGenerator userCredentialsGenerator;
    @Mock
    private AuthenticationService authenticationService;
    @Mock
    private GymMetrics gymMetrics;
    @InjectMocks
    private TrainerServiceImpl service;

    private Trainer trainer(String firstName, String lastName, String username, boolean active) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUserName(username);
        user.setPassword("pass");
        user.setIsActive(active);
        Trainer trainer = new Trainer();
        trainer.setUser(user);
        return trainer;
    }

    @Test
    void createAssignsCredentialsAndPersists() {
        Trainer t = trainer("Anna", "Smith", null, false);
        t.setSpecialization(new TrainingType());

        Trainer result = service.createTrainer(t);

        verify(userCredentialsGenerator).assignCredentials(t.getUser());
        verify(trainerDao).create(t);
        assertSame(t, result);
    }

    @Test
    void createThrowsWhenSpecializationMissing() {
        Trainer t = trainer("Anna", "Smith", null, false);
        assertThrows(IllegalArgumentException.class, () -> service.createTrainer(t));
    }

    @Test
    void getByUsernameAuthenticatesAndReturns() {
        Trainer t = trainer("Anna", "Smith", "Anna.Smith", true);
        when(trainerDao.findByUsername("Anna.Smith")).thenReturn(Optional.of(t));

        Trainer result = service.getTrainerByUsername("Anna.Smith", "pass");

        verify(authenticationService).authenticate("Anna.Smith", "pass");
        assertSame(t, result);
    }

    @Test
    void getByUsernameThrowsWhenAbsent() {
        when(trainerDao.findByUsername("Ghost.User")).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class,
                () -> service.getTrainerByUsername("Ghost.User", "pass"));
    }

    @Test
    void updateCopiesFields() {
        Trainer existing = trainer("Anna", "Smith", "Anna.Smith", true);
        when(trainerDao.findByUsernameWithTrainees("Anna.Smith")).thenReturn(Optional.of(existing));

        Trainer updatedData = trainer("Annie", "Smithson", "ignored", false);

        Trainer result = service.updateTrainer("Anna.Smith", "pass", updatedData);

        assertEquals("Annie", result.getUser().getFirstName());
        assertEquals("Smithson", result.getUser().getLastName());
    }

    @Test
    void changePasswordSetsNewPassword() {
        Trainer existing = trainer("Anna", "Smith", "Anna.Smith", true);
        when(trainerDao.findByUsername("Anna.Smith")).thenReturn(Optional.of(existing));

        service.changeTrainerPassword("Anna.Smith", "pass", "newSecret");

        assertEquals("newSecret", existing.getUser().getPassword());
    }

    @Test
    void activateWhenInactiveSetsActive() {
        Trainer existing = trainer("Anna", "Smith", "Anna.Smith", false);
        when(trainerDao.findByUsername("Anna.Smith")).thenReturn(Optional.of(existing));

        service.activateTrainer("Anna.Smith", "pass");

        assertTrue(existing.getUser().getIsActive());
    }

    @Test
    void deactivateWhenAlreadyInactiveThrows() {
        Trainer existing = trainer("Anna", "Smith", "Anna.Smith", false);
        when(trainerDao.findByUsername("Anna.Smith")).thenReturn(Optional.of(existing));

        assertThrows(IllegalStateException.class, () -> service.deactivateTrainer("Anna.Smith", "pass"));
    }

    @Test
    void deactivateWhenActiveSetsInactive() {
        Trainer existing = trainer("Anna", "Smith", "Anna.Smith", true);
        when(trainerDao.findByUsername("Anna.Smith")).thenReturn(Optional.of(existing));

        service.deactivateTrainer("Anna.Smith", "pass");

        assertFalse(existing.getUser().getIsActive());
    }

    @Test
    void getProfileFetchesTrainer() {
        Trainer existing = trainer("Anna", "Smith", "Anna.Smith", true);
        when(trainerDao.findByUsernameWithTrainees("Anna.Smith")).thenReturn(Optional.of(existing));

        Trainer result = service.getTrainerProfile("Anna.Smith", "pass");

        verify(authenticationService).authenticate("Anna.Smith", "pass");
        assertSame(existing, result);
    }

    @Test
    void createThrowsWhenNameExistsAsTrainee() {
        Trainer t = trainer("Anna", "Smith", null, false);
        t.setSpecialization(new TrainingType());
        when(traineeDao.existsByFirstAndLastName("Anna", "Smith")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.createTrainer(t));
    }
}
