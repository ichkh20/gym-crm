package com.example.service;

import com.example.entity.Trainee;
import com.example.entity.Trainer;

import java.util.List;

public interface TraineeService {

    RegistrationResult<Trainee> createTrainee(Trainee trainee);

    Trainee getTraineeProfile(String username);

    Trainee updateTrainee(String username, Trainee updatedData);

    Trainee updateTrainerList(String username, List<String> trainerUsernames);

    List<Trainer> getUnassignedTrainers(String username);

    void activateTrainee(String username);

    void deactivateTrainee(String username);

    void deleteTrainee(String username);

}
