package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import com.example.metrics.GymMetrics;
import com.example.service.RegistrationResult;
import com.example.service.TraineeService;
import com.example.util.ValidationUtils;
import com.example.workload.ActionType;
import com.example.workload.WorkloadMessageSender;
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
    private final GymMetrics gymMetrics;
    private final WorkloadMessageSender workloadMessageSender;

    @Override
    @Transactional
    public RegistrationResult<Trainee> createTrainee(Trainee trainee) {
        ValidationUtils.validateUser(trainee.getUser());
        if (trainerDao.existsByFirstAndLastName(
                trainee.getUser().getFirstName(), trainee.getUser().getLastName())) {
            throw new IllegalStateException("A trainer is already registered with this name");
        }
        String rawPassword = userCredentialsGenerator.assignCredentials(trainee.getUser());
        traineeDao.create(trainee);
        gymMetrics.traineeRegistered();
        log.info("Created trainee username={}", trainee.getUser().getUserName());
        return new RegistrationResult<>(trainee, rawPassword);
    }

    @Override
    @Transactional(readOnly = true)
    public Trainee getTraineeProfile(String username) {
        log.debug("Selecting trainee profile by username={}", username);
        return traineeDao.findByUsernameWithTrainers(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found: " + username));
    }

    @Override
    @Transactional
    public Trainee updateTrainee(String username, Trainee updatedData) {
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
    public Trainee updateTrainerList(String username, List<String> trainerUsernames) {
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
    public List<Trainer> getUnassignedTrainers(String username) {
        return trainerDao.findUnassignedByTraineeUsername(username);
    }

    @Override
    @Transactional
    public void activateTrainee(String username) {
        setActiveStatus(username, true);
    }

    @Override
    @Transactional
    public void deactivateTrainee(String username) {
        setActiveStatus(username, false);
    }

    @Override
    @Transactional
    public void deleteTrainee(String username) {
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found: " + username));
        for (Training training : trainee.getTrainings()) {
            workloadMessageSender.send(training.getTrainer(), training.getDate(),
                    training.getDuration(), ActionType.DELETE);
        }
        traineeDao.delete(trainee);
        log.info("Deleted trainee username={}", username);
    }

    private void setActiveStatus(String username, boolean activeStatus) {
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
