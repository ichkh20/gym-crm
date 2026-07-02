package com.example.facade;

import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import com.example.service.TraineeService;
import com.example.service.TrainerService;
import com.example.service.TrainingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GymFacade {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    public Trainee createTrainee(Trainee trainee){
        return traineeService.createTrainee(trainee);
    }

    public Trainee getTraineeByUsername(String username, String password){
        return traineeService.getTraineeByUsername(username, password);
    }

    public Trainee updateTrainee(String username, String password, Trainee updatedData){
        return traineeService.updateTrainee(username, password, updatedData);
    }

    public void changeTraineePassword(String username, String password, String newPassword){
        traineeService.changeTraineePassword(username, password, newPassword);
    }

    public void activateTrainee(String username, String password){
        traineeService.activateTrainee(username, password);
    }

    public void deactivateTrainee(String username, String password){
        traineeService.deactivateTrainee(username, password);
    }

    public void deleteTrainee(String username, String password){
        traineeService.deleteTrainee(username, password);
    }

    public Trainee updateTrainerList(String username, String password, List<String> trainerUsernames){
        return traineeService.updateTrainerList(username, password, trainerUsernames);
    }

    public List<Trainer> getUnassignedTrainers(String username, String password){
        return traineeService.getUnassignedTrainers(username, password);
    }



    public Trainer createTrainer(Trainer trainer){
        return trainerService.createTrainer(trainer);
    }

    public Trainer getTrainerByUsername(String username, String password){
        return trainerService.getTrainerByUsername(username, password);
    }

    public Trainer updateTrainer(String username, String password, Trainer updatedData){
        return trainerService.updateTrainer(username, password, updatedData);
    }

    public void changeTrainerPassword(String username, String password, String newPassword){
        trainerService.changeTrainerPassword(username, password, newPassword);
    }

    public void activateTrainer(String username, String password){
        trainerService.activateTrainer(username, password);
    }

    public void deactivateTrainer(String username, String password){
        trainerService.deactivateTrainer(username, password);
    }



    public Training addTraining(String traineeUsername, String password, String trainerUsername,
                                String trainingName, LocalDate date, Long duration){
        return trainingService.addTraining(traineeUsername, password, trainerUsername,
                trainingName, date, duration);
    }

    public List<Training> getTraineeTrainings(String traineeUsername, String password,
                                              LocalDate fromDate, LocalDate toDate,
                                              String trainerFirstName, String trainingTypeName){
        return trainingService.getTraineeTrainings(traineeUsername, password, fromDate, toDate,
                trainerFirstName, trainingTypeName);
    }

    public List<Training> getTrainerTrainings(String trainerUsername, String password,
                                              LocalDate fromDate, LocalDate toDate,
                                              String traineeFirstName){
        return trainingService.getTrainerTrainings(trainerUsername, password, fromDate, toDate,
                traineeFirstName);
    }
}
