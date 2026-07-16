package com.example.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class TraineeProfileResponse {
    private final String username;
    private final String firstName;
    private final String lastName;
    private final LocalDate dateOfBirth;
    private final String address;
    private final Boolean isActive;
    private final List<TrainerSummary> trainers;
}
