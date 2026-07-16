package com.example.mapper;

import com.example.dto.TraineeTrainingResponse;
import com.example.dto.TrainerTrainingResponse;
import com.example.entity.Training;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TrainingMapper {

    public TraineeTrainingResponse toTraineeTrainingResponse(Training training) {
        return TraineeTrainingResponse.builder()
                .trainingName(training.getName())
                .trainingDate(training.getDate())
                .trainingType(training.getType().getTypeName())
                .trainingDuration(training.getDuration())
                .trainerName(training.getTrainer().getUser().getFirstName())
                .build();
    }

    public List<TraineeTrainingResponse> toTraineeTrainingResponseList(List<Training> trainings) {
        return trainings.stream().map(this::toTraineeTrainingResponse).toList();
    }

    public TrainerTrainingResponse toTrainerTrainingResponse(Training training) {
        return TrainerTrainingResponse.builder()
                .trainingName(training.getName())
                .trainingDate(training.getDate())
                .trainingType(training.getType().getTypeName())
                .trainingDuration(training.getDuration())
                .traineeName(training.getTrainee().getUser().getFirstName())
                .build();
    }

    public List<TrainerTrainingResponse> toTrainerTrainingResponseList(List<Training> trainings) {
        return trainings.stream().map(this::toTrainerTrainingResponse).toList();
    }
}
