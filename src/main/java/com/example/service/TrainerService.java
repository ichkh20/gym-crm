package com.example.service;

import com.example.entity.Trainer;

public interface TrainerService {

    RegistrationResult<Trainer> createTrainer(Trainer trainer);

    Trainer getTrainerProfile(String username);

    Trainer updateTrainer(String username, Trainer updatedData);

    void activateTrainer(String username);

    void deactivateTrainer(String username);

}
