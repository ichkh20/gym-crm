package com.example.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class TrainerProfileResponse {
    private final String username;
    private final String firstName;
    private final String lastName;
    private final String specialization;
    private final Boolean isActive;
    private final List<TraineeSummary> trainees;
}
