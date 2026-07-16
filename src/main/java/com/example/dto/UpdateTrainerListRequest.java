package com.example.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UpdateTrainerListRequest {
    @NotEmpty
    private List<String> trainers;
}
