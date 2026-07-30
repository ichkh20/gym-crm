package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import com.example.entity.User;
import com.example.util.PasswordGenerator;
import com.example.util.UsernameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserCredentialsGenerator generator;

    @Test
    void assignCredentialsSetsUsernameHashedPasswordAndActive() {
        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");

        when(usernameGenerator.generate(eq("John"), eq("Doe"), any())).thenReturn("John.Doe");
        when(passwordGenerator.generate()).thenReturn("Abcd123456");
        when(passwordEncoder.encode("Abcd123456")).thenReturn("hashed");

        String rawPassword = generator.assignCredentials(user);

        assertEquals("John.Doe", user.getUserName());
        assertEquals("Abcd123456", rawPassword);
        assertEquals("hashed", user.getPassword());
        assertTrue(user.getIsActive());
    }

    @Test
    void takenPredicateChecksBothTraineeAndTrainerDaos() {
        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");
        when(passwordGenerator.generate()).thenReturn("Abcd123456");
        when(usernameGenerator.generate(eq("John"), eq("Doe"), any())).thenAnswer(invocation -> {
            Predicate<String> taken = invocation.getArgument(2);
            taken.test("John.Doe");
            return "John.Doe";
        });
        when(traineeDao.existsByUsername("John.Doe")).thenReturn(false);
        when(trainerDao.existsByUsername("John.Doe")).thenReturn(false);

        generator.assignCredentials(user);

        assertEquals("John.Doe", user.getUserName());
    }
}
