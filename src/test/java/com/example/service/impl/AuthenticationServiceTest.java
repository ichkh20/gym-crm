package com.example.service.impl;

import com.example.dao.UserDao;
import com.example.entity.User;
import com.example.exception.AuthenticationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserDao userDao;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private AuthenticationService service;

    private User userWithPassword(String password) {
        User user = new User();
        user.setUserName("John.Doe");
        user.setPassword(password);
        return user;
    }

    @Test
    void authenticatePassesWhenPasswordMatches() {
        when(userDao.findByUsername("John.Doe")).thenReturn(Optional.of(userWithPassword("hashed")));
        when(passwordEncoder.matches("secret", "hashed")).thenReturn(true);
        assertDoesNotThrow(() -> service.authenticate("John.Doe", "secret"));
    }

    @Test
    void authenticateThrowsWhenPasswordWrong() {
        when(userDao.findByUsername("John.Doe")).thenReturn(Optional.of(userWithPassword("secret")));
        assertThrows(AuthenticationException.class, () -> service.authenticate("John.Doe", "wrong"));
    }

    @Test
    void authenticateThrowsWhenUserAbsent() {
        when(userDao.findByUsername("Ghost.User")).thenReturn(Optional.empty());
        assertThrows(AuthenticationException.class, () -> service.authenticate("Ghost.User", "secret"));
    }

    @Test
    void changePasswordUpdatesUserWhenOldPasswordMatches() {
        when(userDao.findByUsername("John.Doe")).thenReturn(Optional.of(userWithPassword("oldHash")));
        when(passwordEncoder.matches("oldPass", "oldHash")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("hashedNew");

        service.changePassword("John.Doe", "oldPass", "newPass");

        assertEquals("hashedNew", userDao.findByUsername("John.Doe").orElseThrow().getPassword());
    }

    @Test
    void changePasswordThrowsWhenOldPasswordWrong() {
        when(userDao.findByUsername("John.Doe")).thenReturn(Optional.of(userWithPassword("oldPass")));
        assertThrows(AuthenticationException.class,
                () -> service.changePassword("John.Doe", "wrong", "newPass"));
    }
}
