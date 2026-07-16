package com.example.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class TrainerSummary {
    private final String username;
    private final String firstName;
    private final String lastName;
    private final String specialization;
}
