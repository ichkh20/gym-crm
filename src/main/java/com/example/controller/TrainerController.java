package com.example.controller;

import com.example.dto.RegistrationResponse;
import com.example.dto.TrainerProfileResponse;
import com.example.dto.TrainerRegistrationRequest;
import com.example.dto.TrainerTrainingResponse;
import com.example.dto.UpdateStatusRequest;
import com.example.dto.UpdateTrainerProfileRequest;
import com.example.entity.Trainer;
import com.example.entity.Training;
import com.example.mapper.TrainerMapper;
import com.example.mapper.TrainingMapper;
import com.example.security.Credentials;
import com.example.service.TrainerService;
import com.example.service.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/trainers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Trainer", description = "Trainer registration, profile and trainings")
public class TrainerController {
    private final TrainerService trainerService;
    private final TrainerMapper trainerMapper;
    private final TrainingService trainingService;
    private final TrainingMapper trainingMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new trainer, returning the generated username and password")
    public RegistrationResponse register(@Valid @RequestBody TrainerRegistrationRequest request) {
        log.info("REST register trainer firstName={} lastName={}",
                request.getFirstName(), request.getLastName());
        Trainer created = trainerService.createTrainer(trainerMapper.toEntity(request));
        return trainerMapper.toRegistrationResponse(created);
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get a trainer profile by username")
    public TrainerProfileResponse getProfile(@PathVariable String username, Credentials credentials) {
        log.info("REST get trainer profile username={}", username);
        Trainer trainer = trainerService.getTrainerProfile(username, credentials.password());
        return trainerMapper.toProfileResponse(trainer);
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update a trainer profile (specialization is read-only)")
    public TrainerProfileResponse updateProfile(@PathVariable String username,
                                                @Valid @RequestBody UpdateTrainerProfileRequest request,
                                                Credentials credentials) {
        log.info("REST update trainer profile username={}", username);
        Trainer updated = trainerService.updateTrainer(
                username, credentials.password(), trainerMapper.toEntity(request));
        return trainerMapper.toProfileResponse(updated);
    }

    @PatchMapping("/{username}/status")
    @Operation(summary = "Activate or deactivate a trainer")
    public void updateTrainerStatus(@PathVariable String username,
                                    @Valid @RequestBody UpdateStatusRequest request,
                                    Credentials credentials) {
        log.info("REST update trainer status username={} status={}", username, request.getIsActive());
        if (Boolean.TRUE.equals(request.getIsActive())) {
            trainerService.activateTrainer(username, credentials.password());
        } else {
            trainerService.deactivateTrainer(username, credentials.password());
        }
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get the trainer's trainings, optionally filtered by date/trainee")
    public List<TrainerTrainingResponse> getTrainings(
            @PathVariable String username,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
            @RequestParam(required = false) String traineeName,
            Credentials credentials) {
        log.info("REST get trainer trainings username={}", username);
        List<Training> trainings = trainingService.getTrainerTrainings(
                username, credentials.password(), periodFrom, periodTo, traineeName);
        return trainingMapper.toTrainerTrainingResponseList(trainings);
    }
}
