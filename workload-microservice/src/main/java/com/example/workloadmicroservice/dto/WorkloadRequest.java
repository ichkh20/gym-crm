package com.example.workloadmicroservice.dto;

import com.example.workloadmicroservice.entity.ActionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkloadRequest {
    @NotBlank
    private String userName;
    private String firstName;
    private String lastName;
    @NotNull
    private Boolean active;
    @NotNull
    private LocalDate trainingDate;
    @NotNull @Positive
    private Long duration;
    @NotNull
    private ActionType actionType;
}
