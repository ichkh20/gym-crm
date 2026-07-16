package com.example.service;

import com.example.entity.Trainee;
import com.example.entity.Trainer;

import java.util.List;

public interface TraineeService {

    Trainee createTrainee(Trainee trainee);

    Trainee getTraineeByUsername(String username, String password);

    Trainee getTraineeProfile(String username, String password);

    Trainee updateTrainee(String username, String password, Trainee updatedData);

    Trainee updateTrainerList(String username, String password, List<String> trainerUsernames);

    List <Trainer> getUnassignedTrainers(String username, String password);

    void changeTraineePassword(String username, String password, String newPassword);

    void activateTrainee(String username, String password);

    void deactivateTrainee(String username, String password);

    void deleteTrainee(String username, String password);

}
