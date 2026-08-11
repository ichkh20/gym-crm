package com.example.workloadmicroservice.controller;

import com.example.workloadmicroservice.dto.WorkloadRequest;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse;
import com.example.workloadmicroservice.service.WorkloadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workload")
@RequiredArgsConstructor
@Slf4j
public class WorkloadController {

    private final WorkloadService workloadService;

    @PostMapping
    public void updateWorkload(@Valid @RequestBody WorkloadRequest request) {
        log.info("REST update workload username={} action={} date={} duration={}",
                request.getUserName(), request.getActionType(),
                request.getTrainingDate(), request.getDuration());
        workloadService.apply(request);
    }

    @GetMapping("/{username}")
    public WorkloadSummaryResponse getWorkload(@PathVariable String username) {
        log.info("REST get workload summary username={}", username);
        return workloadService.getSummary(username);
    }
}
