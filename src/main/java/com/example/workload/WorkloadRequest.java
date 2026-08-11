package com.example.workload;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkloadRequest {
    private String userName;
    private String firstName;
    private String lastName;
    private boolean active;
    private LocalDate trainingDate;
    private long duration;
    private ActionType actionType;
}
