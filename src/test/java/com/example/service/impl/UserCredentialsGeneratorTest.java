package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.util.PasswordGenerator;
import com.example.util.UsernameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserCredentialsGeneratorTest {

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    @InjectMocks
    private UserCredentialsGenerator userCredentialsGenerator;

    @Test
    void assignCredentialsSetsUsernamePasswordAndActive() {
        Trainee user = new Trainee();
        user.setFirstName("John");
        user.setLastName("Doe");
        when(usernameGenerator.generate(anyString(), anyString(), any())).thenReturn("John.Doe");
        when(passwordGenerator.generate()).thenReturn("Pass123456");

        userCredentialsGenerator.assignCredentials(user);

        assertEquals("John.Doe", user.getUserName());
        assertEquals("Pass123456", user.getPassword());
        assertTrue(user.getIsActive());
    }

    @Test
    void assignCredentialsCollectsUsernamesFromBothDaos() {
        Trainee user = new Trainee();
        user.setFirstName("John");
        user.setLastName("Doe");

        Trainee existingTrainee = new Trainee();
        existingTrainee.setUserName("Existing.Trainee");
        Trainer existingTrainer = new Trainer();
        existingTrainer.setUserName("Existing.Trainer");
        when(traineeDao.findAll()).thenReturn(List.of(existingTrainee));
        when(trainerDao.findAll()).thenReturn(List.of(existingTrainer));

        userCredentialsGenerator.assignCredentials(user);

        verify(usernameGenerator).generate(eq("John"), eq("Doe"),
                eq(Set.of("Existing.Trainee", "Existing.Trainer")));
    }
}
