package com.example.service.impl;

import com.example.dao.UserDao;
import com.example.entity.User;
import com.example.exception.AuthenticationException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public void authenticate(String username, String password) {
        boolean matches = userDao.findByUsername(username)
                .map(user -> passwordEncoder.matches(password, user.getPassword()))
                .orElse(false);
        if (!matches) {
            log.warn("Authentication failed for username={}", username);
            throw new AuthenticationException("Invalid username or password");
        }
        log.debug("Authenticated username={}", username);
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        authenticate(username, oldPassword);
        User user = userDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + username));
        String hashedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(hashedPassword);
        log.info("Password changed for username={}", username);
    }
}
