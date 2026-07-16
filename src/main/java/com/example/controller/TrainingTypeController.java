package com.example.controller;

import com.example.dto.TrainingTypeResponse;
import com.example.mapper.TrainingTypeMapper;
import com.example.service.impl.TrainingTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/training-types")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Training Type", description = "Reference list of training types")
public class TrainingTypeController {

    private final TrainingTypeService trainingTypeService;
    private final TrainingTypeMapper trainingTypeMapper;

    @GetMapping
    @Operation(summary = "Get all training types")
    public List<TrainingTypeResponse> getTrainingTypes() {
        log.info("REST get training types");
        return trainingTypeMapper.toResponseList(trainingTypeService.getAll());
    }
}
