package com.example.facade;

import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import com.example.service.TraineeService;
import com.example.service.TrainerService;
import com.example.service.TrainingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GymFacade {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    public Trainee createTrainee(Trainee trainee){
        return traineeService.createTrainee(trainee);
    }

    public Trainee updateTrainee(Trainee trainee){
        return traineeService.updateTrainee(trainee);
    }

    public void deleteTrainee(Trainee trainee){
        traineeService.deleteTrainee(trainee);
    }

    public Optional<Trainee> selectTrainee(Long id){
        return traineeService.selectTrainee(id);
    }



    public Trainer createTrainer(Trainer trainer){
        return trainerService.createTrainer(trainer);
    }

    public Trainer updateTrainer(Trainer trainer){
        return trainerService.updateTrainer(trainer);
    }

    public Optional<Trainer> selectTrainer(Long id){
        return trainerService.selectTrainer(id);
    }



    public Training createTraining(Training training){
        return trainingService.createTraining(training);
    }
    public Optional<Training> selectTraining(Long id){
        return trainingService.selectTraining(id);
    }
}
