package com.example.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class TrainingTypeResponse {
    private final Long id;
    private final String name;
}
