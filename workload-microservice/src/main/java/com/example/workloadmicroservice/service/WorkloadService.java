package com.example.workloadmicroservice.service;

import com.example.workloadmicroservice.dto.WorkloadRequest;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse.MonthSummary;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse.YearSummary;
import com.example.workloadmicroservice.entity.ActionType;
import com.example.workloadmicroservice.entity.TrainerWorkload;
import com.example.workloadmicroservice.repository.WorkloadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Month;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkloadService {

    private final WorkloadRepository workloadRepository;

    public void apply(WorkloadRequest request) {
        TrainerWorkload workload = workloadRepository.findOrCreate(request.getUserName());
        synchronized (workload) {
            workload.setFirstName(request.getFirstName());
            workload.setLastName(request.getLastName());
            workload.setActive(Boolean.TRUE.equals(request.getActive()));

            int year = request.getTrainingDate().getYear();
            Month month = request.getTrainingDate().getMonth();
            Map<Month, Long> months = workload.getMonthlyMinutes()
                    .computeIfAbsent(year, y -> new EnumMap<>(Month.class));

            long current = months.getOrDefault(month, 0L);
            long updated = request.getActionType() == ActionType.ADD
                    ? current + request.getDuration()
                    : current - request.getDuration();

            if (updated > 0) {
                months.put(month, updated);
            } else {
                months.remove(month);
                if (months.isEmpty()) {
                    workload.getMonthlyMinutes().remove(year);
                }
            }
            log.debug("Applied {} of {} minutes for username={} {}/{}",
                    request.getActionType(), request.getDuration(), request.getUserName(), month, year);
        }
    }

    public WorkloadSummaryResponse getSummary(String username) {
        TrainerWorkload workload = workloadRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No workload recorded for trainer: " + username));

        synchronized (workload) {
            List<YearSummary> years = workload.getMonthlyMinutes().entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .map(yearEntry -> new YearSummary(
                            yearEntry.getKey(),
                            yearEntry.getValue().entrySet().stream()
                                    .map(monthEntry -> new MonthSummary(monthEntry.getKey(), monthEntry.getValue()))
                                    .toList()))
                    .toList();

            return new WorkloadSummaryResponse(
                    workload.getUsername(), workload.getFirstName(),
                    workload.getLastName(), workload.isActive(), years);
        }
    }
}
