package com.example.service;

import com.example.entity.Trainee;

import java.util.Optional;

public interface TraineeService {

    Trainee createTrainee(Trainee trainee);

    Trainee updateTrainee(Trainee trainee);

    void deleteTrainee(Trainee trainee);

    Optional<Trainee> selectTrainee(Long id);

}
