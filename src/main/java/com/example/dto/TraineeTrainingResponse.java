package com.example.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class TraineeTrainingResponse {
    private final String trainingName;
    private final LocalDate trainingDate;
    private final String trainingType;
    private final Long trainingDuration;
    private final String trainerName;
}
