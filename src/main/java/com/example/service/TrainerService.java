package com.example.service;

import com.example.entity.Trainer;

import java.util.Optional;

public interface TrainerService {

    Trainer createTrainer(Trainer trainer);

    Trainer updateTrainer(Trainer trainer);

    Optional<Trainer> selectTrainer(Long id);

}
