package com.example.service;

import com.example.entity.Training;

import java.time.LocalDate;
import java.util.List;

public interface TrainingService {

    Training addTraining(String traineeUsername, String password, String trainerUsername,
                         String trainingName, LocalDate date, Long duration);

    List<Training> getTraineeTrainings(String traineeUsername, String password,
                                       LocalDate fromDate, LocalDate toDate,
                                       String trainerFirstName, String trainingTypeName);

    List<Training> getTrainerTrainings(String trainerUsername, String password,
                                       LocalDate fromDate, LocalDate toDate,
                                       String traineeFirstName);

}
