package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.metrics.GymMetrics;
import com.example.service.TraineeService;
import com.example.util.ValidationUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class TraineeServiceImpl implements TraineeService {

    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final UserCredentialsGenerator userCredentialsGenerator;
    private final AuthenticationService authenticationService;
    private final GymMetrics gymMetrics;

    @Override
    @Transactional
    public Trainee createTrainee(Trainee trainee) {
        ValidationUtils.validateUser(trainee.getUser());
        if (trainerDao.existsByFirstAndLastName(
                trainee.getUser().getFirstName(), trainee.getUser().getLastName())) {
            throw new IllegalStateException("A trainer is already registered with this name");
        }
        userCredentialsGenerator.assignCredentials(trainee.getUser());
        traineeDao.create(trainee);
        gymMetrics.traineeRegistered();
        log.info("Created trainee username={}", trainee.getUser().getUserName());
        return trainee;
    }

    @Override
    @Transactional(readOnly = true)
    public Trainee getTraineeByUsername(String username, String password) {
        authenticationService.authenticate(username, password);
        log.debug("Selecting trainee by username={}", username);
        return traineeDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found: " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public Trainee getTraineeProfile(String username, String password) {
        authenticationService.authenticate(username, password);
        log.debug("Selecting trainee profile by username={}", username);
        return traineeDao.findByUsernameWithTrainers(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found: " + username));
    }

    @Override
    @Transactional
    public Trainee updateTrainee(String username, String password, Trainee updatedData) {
        authenticationService.authenticate(username, password);
        ValidationUtils.validateUser(updatedData.getUser());
        Trainee trainee = traineeDao.findByUsernameWithTrainers(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found: " + username));
        trainee.getUser().setFirstName(updatedData.getUser().getFirstName());
        trainee.getUser().setLastName(updatedData.getUser().getLastName());
        trainee.getUser().setIsActive(updatedData.getUser().getIsActive());
        trainee.setDateOfBirth(updatedData.getDateOfBirth());
        trainee.setAddress(updatedData.getAddress());
        log.info("Updated trainee username={}", username);
        return trainee;
    }

    @Override
    @Transactional
    public Trainee updateTrainerList(String username, String password, List<String> trainerUsernames) {
        authenticationService.authenticate(username, password);

        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found: " + username));

        Set<Trainer> newRoster = trainerUsernames.stream()
                .map(u -> trainerDao.findByUsername(u)
                        .orElseThrow(() -> new EntityNotFoundException("Trainer not found: " + u)))
                .collect(Collectors.toSet());

        trainee.getTrainers().clear();
        trainee.getTrainers().addAll(newRoster);
        log.info("Updated trainer list for trainee username={} -> {} trainers", username, newRoster.size());
        return trainee;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trainer> getUnassignedTrainers(String username, String password) {
        authenticationService.authenticate(username, password);
        return trainerDao.findUnassignedByTraineeUsername(username);
    }

    @Override
    @Transactional
    public void changeTraineePassword(String username, String password, String newPassword) {
        authenticationService.authenticate(username, password);
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found: " + username));
        trainee.getUser().setPassword(newPassword);
        log.info("Password changed for trainee username={}", username);
    }

    @Override
    @Transactional
    public void activateTrainee(String username, String password) {
        setActiveStatus(username, password, true);
    }

    @Override
    @Transactional
    public void deactivateTrainee(String username, String password) {
        setActiveStatus(username, password, false);
    }

    @Override
    @Transactional
    public void deleteTrainee(String username, String password) {
        authenticationService.authenticate(username, password);
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found: " + username));
        traineeDao.delete(trainee);
        log.info("Deleted trainee username={}", username);
    }

    private void setActiveStatus(String username, String password, boolean activeStatus) {
        authenticationService.authenticate(username, password);
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found: " + username));
        if (Boolean.valueOf(activeStatus).equals(trainee.getUser().getIsActive())) {
            throw new IllegalStateException(
                    "Trainee already in active=" + activeStatus + " state: " + username);
        }
        trainee.getUser().setIsActive(activeStatus);
        log.info("Set active={} for trainee username={}", activeStatus, username);
    }
}
