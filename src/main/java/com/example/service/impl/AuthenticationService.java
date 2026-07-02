package com.example.service.impl;

import com.example.dao.UserDao;
import com.example.exception.AuthenticationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserDao userDao;

    @Transactional(readOnly = true)
    public void authenticate(String username, String password) {
        boolean matches = userDao.findByUsername(username)
                .map(user -> user.getPassword().equals(password))
                .orElse(false);
        if (!matches) {
            log.warn("Authentication failed for username={}", username);
            throw new AuthenticationException("Invalid username or password");
        }
        log.debug("Authenticated username={}", username);
    }
}
