package com.example.config;

import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class StorageData {
    private List<Trainee> trainees;
    private List<Trainer> trainers;
    private List<Training> trainings;
}
