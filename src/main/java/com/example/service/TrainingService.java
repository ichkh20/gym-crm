package com.example.service;

import com.example.entity.Training;

import java.util.Optional;

public interface TrainingService {
    Training createTraining(Training training);
    Optional<Training> selectTraining(Long id);
}
