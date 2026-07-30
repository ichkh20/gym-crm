package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import com.example.entity.User;
import com.example.util.PasswordGenerator;
import com.example.util.UsernameGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class UserCredentialsGenerator {

    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;
    private final PasswordEncoder passwordEncoder;

    public String assignCredentials(User user) {
        String username = usernameGenerator.generate(
                user.getFirstName(),
                user.getLastName(),
                name -> traineeDao.existsByUsername(name) || trainerDao.existsByUsername(name));

        user.setUserName(username);
        String password = passwordGenerator.generate();
        user.setPassword(passwordEncoder.encode(password));
        user.setIsActive(true);

        log.debug("Generated credentials for username={}", username);
        return password;
    }
}
