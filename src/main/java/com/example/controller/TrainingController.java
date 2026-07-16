package com.example.controller;

import com.example.dto.AddTrainingRequest;
import com.example.security.Credentials;
import com.example.service.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trainings")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Training", description = "Add trainings")
public class TrainingController {
    private final TrainingService trainingService;

    @PostMapping
    @Operation(summary = "Add a training between a trainee and a trainer")
    public void addTraining(@Valid @RequestBody AddTrainingRequest request,
                            Credentials credentials) {
        log.info("REST add training traineeUsername={} trainerUsername={} name={}",
                request.getTraineeUsername(), request.getTrainerUsername(), request.getTrainingName());
        trainingService.addTraining(
                request.getTraineeUsername(),
                credentials.password(),
                request.getTrainerUsername(),
                request.getTrainingName(),
                request.getTrainingDate(),
                request.getDuration()
        );
    }
}
