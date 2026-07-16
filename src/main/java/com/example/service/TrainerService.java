package com.example.service;

import com.example.entity.Trainer;

public interface TrainerService {

    Trainer createTrainer(Trainer trainer);

    Trainer getTrainerByUsername(String username, String password);

    Trainer getTrainerProfile(String username, String password);

    Trainer updateTrainer(String username, String password, Trainer updatedData);

    void changeTrainerPassword(String username, String password, String newPassword);

    void activateTrainer(String username, String password);

    void deactivateTrainer(String username, String password);

}
