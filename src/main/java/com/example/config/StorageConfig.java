package com.example.config;

import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class StorageConfig {

    @Bean
    public Map<Long, Trainee> traineeStorage(){
        return new HashMap<>();
    }
    @Bean
    public Map<Long, Trainer> trainerStorage(){
        return new HashMap<>();
    }
    @Bean
    public Map<Long, Training>  trainingStorage(){
        return new HashMap<>();
    }

}
