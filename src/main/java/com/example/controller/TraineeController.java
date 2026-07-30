package com.example.controller;

import com.example.dto.*;
import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import com.example.mapper.TraineeMapper;
import com.example.mapper.TrainerMapper;
import com.example.mapper.TrainingMapper;
import com.example.security.JwtService;
import com.example.service.RegistrationResult;
import com.example.service.TraineeService;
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
@RequestMapping("/api/trainees")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Trainee", description = "Trainee registration, profile and relationships")
public class TraineeController {

    private final TraineeService traineeService;
    private final TraineeMapper traineeMapper;
    private final TrainerMapper trainerMapper;
    private final TrainingService trainingService;
    private final TrainingMapper trainingMapper;
    private final JwtService jwtService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new trainee, returning the generated username, password and token")
    public RegistrationResponse register(@Valid @RequestBody TraineeRegistrationRequest request) {
        log.info("REST register trainee firstName={} lastName={}",
                request.getFirstName(), request.getLastName());

        RegistrationResult<Trainee> created = traineeService.createTrainee(traineeMapper.toEntity(request));
        String token = jwtService.generateToken(created.entity().getUser().getUserName());
        return traineeMapper.toRegistrationResponse(created, token);
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get a trainee profile by username")
    public TraineeProfileResponse getProfile(@PathVariable String username) {
        log.info("REST get trainee profile username={}", username);
        Trainee trainee = traineeService.getTraineeProfile(username);
        return traineeMapper.toProfileResponse(trainee);
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update a trainee profile")
    public TraineeProfileResponse updateProfile(@PathVariable String username,
                                                @Valid @RequestBody UpdateTraineeProfileRequest request) {
        log.info("REST update trainee profile username={}", username);
        Trainee updated = traineeService.updateTrainee(username, traineeMapper.toEntity(request));
        return traineeMapper.toProfileResponse(updated);
    }

    @DeleteMapping("/{username}")
    @Operation(summary = "Delete a trainee profile (cascades to their trainings)")
    public void deleteTrainee(@PathVariable String username) {
        log.info("REST delete trainee username={}", username);
        traineeService.deleteTrainee(username);
    }

    @PatchMapping("/{username}/status")
    @Operation(summary = "Activate or deactivate a trainee")
    public void updateTraineeStatus(@PathVariable String username,
                                    @Valid @RequestBody UpdateStatusRequest request) {
        log.info("REST update trainee status username={} status={}", username, request.getIsActive());
        if (Boolean.TRUE.equals(request.getIsActive())) {
            traineeService.activateTrainee(username);
        } else {
            traineeService.deactivateTrainee(username);
        }
    }

    @GetMapping("/{username}/unassigned-trainers")
    @Operation(summary = "Get active trainers not assigned to the trainee")
    public List<TrainerSummary> getUnassignedTrainers(@PathVariable String username) {
        log.info("REST get unassigned trainers username={}", username);
        List<Trainer> trainers = traineeService.getUnassignedTrainers(username);
        return trainerMapper.toSummaryList(trainers);
    }

    @PutMapping("/{username}/trainers")
    @Operation(summary = "Replace the trainee's list of assigned trainers")
    public List<TrainerSummary> updateTrainerList(@PathVariable String username,
                                                  @Valid @RequestBody UpdateTrainerListRequest request) {
        log.info("REST update trainer list for trainee username={}", username);
        Trainee updated = traineeService.updateTrainerList(username, request.getTrainers());
        return trainerMapper.toSummaryList(updated.getTrainers());
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get the trainee's trainings, optionally filtered by date/trainer/type")
    public List<TraineeTrainingResponse> getTrainings(
            @PathVariable String username,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
            @RequestParam(required = false) String trainerName,
            @RequestParam(required = false) String trainingType) {
        log.info("REST get trainee trainings username={}", username);
        List<Training> trainings = trainingService.getTraineeTrainings(
                username, periodFrom, periodTo, trainerName, trainingType);
        return trainingMapper.toTraineeTrainingResponseList(trainings);
    }
}
