package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import com.example.entity.Trainer;
import com.example.metrics.GymMetrics;
import com.example.service.TrainerService;
import com.example.util.ValidationUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@Service
@Slf4j
@RequiredArgsConstructor
public class TrainerServiceImpl implements TrainerService {

    private final TrainerDao trainerDao;
    private final TraineeDao traineeDao;
    private final UserCredentialsGenerator userCredentialsGenerator;
    private final AuthenticationService authenticationService;
    private final GymMetrics gymMetrics;

    @Override
    @Transactional
    public Trainer createTrainer(Trainer trainer) {
        ValidationUtils.validateUser(trainer.getUser());
        Assert.notNull(trainer.getSpecialization(), "Specialization is required");
        if (traineeDao.existsByFirstAndLastName(
                trainer.getUser().getFirstName(), trainer.getUser().getLastName())) {
            throw new IllegalStateException("A trainee is already registered with this name");
        }
        userCredentialsGenerator.assignCredentials(trainer.getUser());
        trainerDao.create(trainer);
        gymMetrics.trainerRegistered();
        log.info("Created trainer username={}", trainer.getUser().getUserName());
        return trainer;
    }

    @Override
    @Transactional(readOnly = true)
    public Trainer getTrainerProfile(String username, String password) {
        authenticationService.authenticate(username, password);
        log.debug("Selecting trainer profile by username={}", username);
        return trainerDao.findByUsernameWithTrainees(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found: " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public Trainer getTrainerByUsername(String username, String password) {
        authenticationService.authenticate(username, password);
        log.debug("Selecting trainer by username={}", username);
        return trainerDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found: " + username));
    }

    @Override
    @Transactional
    public Trainer updateTrainer(String username, String password, Trainer updatedData) {
        authenticationService.authenticate(username, password);
        ValidationUtils.validateUser(updatedData.getUser());
        Trainer trainer = trainerDao.findByUsernameWithTrainees(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found: " + username));
        trainer.getUser().setFirstName(updatedData.getUser().getFirstName());
        trainer.getUser().setLastName(updatedData.getUser().getLastName());
        trainer.getUser().setIsActive(updatedData.getUser().getIsActive());
        log.info("Updated trainer username={}", username);
        return trainer;
    }

    @Override
    @Transactional
    public void changeTrainerPassword(String username, String password, String newPassword) {
        authenticationService.authenticate(username, password);
        Trainer trainer = trainerDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found: " + username));
        trainer.getUser().setPassword(newPassword);
        log.info("Password changed for trainer username={}", username);
    }

    @Override
    @Transactional
    public void activateTrainer(String username, String password) {
        setActiveStatus(username, password, true);
    }

    @Override
    @Transactional
    public void deactivateTrainer(String username, String password) {
        setActiveStatus(username, password, false);
    }

    private void setActiveStatus(String username, String password, boolean activeStatus) {
        authenticationService.authenticate(username, password);
        Trainer trainer = trainerDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found: " + username));
        if (Boolean.valueOf(activeStatus).equals(trainer.getUser().getIsActive())) {
            throw new IllegalStateException(
                    "Trainer already in active=" + activeStatus + " state: " + username);
        }
        trainer.getUser().setIsActive(activeStatus);
        log.info("Set active={} for trainer username={}", activeStatus, username);
    }
}
