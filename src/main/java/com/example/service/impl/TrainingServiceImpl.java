package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import com.example.dao.TrainingDao;
import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import com.example.metrics.GymMetrics;
import com.example.service.TrainingService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class TrainingServiceImpl implements TrainingService {

    private final TrainingDao trainingDao;
    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final AuthenticationService authenticationService;
    private final GymMetrics gymMetrics;

    @Override
    @Transactional
    public Training addTraining(String traineeUsername, String password, String trainerUsername,
                                String trainingName, LocalDate date, Long duration) {
        authenticationService.authenticate(traineeUsername, password);
        Assert.hasText(trainingName, "Training name is required");
        Assert.notNull(date, "Training date is required");
        Assert.notNull(duration, "Training duration is required");

        Trainee trainee = traineeDao.findByUsername(traineeUsername)
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found: " + traineeUsername));
        Trainer trainer = trainerDao.findByUsername(trainerUsername)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found: " + trainerUsername));

        Training training = new Training();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setName(trainingName);
        training.setDate(date);
        training.setDuration(duration);
        training.setType(trainer.getSpecialization());

        trainingDao.create(training);
        gymMetrics.trainingAdded();
        log.info("Added training name={} traineeUsername={} trainerUsername={}",
                trainingName, traineeUsername, trainerUsername);
        return training;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> getTraineeTrainings(String traineeUsername, String password,
                                              LocalDate fromDate, LocalDate toDate,
                                              String trainerFirstName, String trainingTypeName) {
        authenticationService.authenticate(traineeUsername, password);
        return trainingDao.findTraineeTrainings(traineeUsername, fromDate, toDate,
                trainerFirstName, trainingTypeName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> getTrainerTrainings(String trainerUsername, String password,
                                              LocalDate fromDate, LocalDate toDate,
                                              String traineeFirstName) {
        authenticationService.authenticate(trainerUsername, password);
        return trainingDao.findTrainerTrainings(trainerUsername, fromDate, toDate, traineeFirstName);
    }
}
