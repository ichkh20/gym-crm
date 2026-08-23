package com.example.workloadmicroservice.service;

import com.example.workloadmicroservice.document.WorkloadDocument;
import com.example.workloadmicroservice.dto.WorkloadRequest;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse.MonthSummary;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse.YearSummary;
import com.example.workloadmicroservice.entity.ActionType;
import com.example.workloadmicroservice.repository.WorkloadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Month;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkloadService {

    private final WorkloadRepository workloadRepository;

    public void apply(WorkloadRequest request) {
        WorkloadDocument document = workloadRepository.findById(request.getUserName())
                .orElseGet(() -> newDocument(request.getUserName()));

        document.setFirstName(request.getFirstName());
        document.setLastName(request.getLastName());
        document.setActive(Boolean.TRUE.equals(request.getActive()));

        int yearValue = request.getTrainingDate().getYear();
        int monthValue = request.getTrainingDate().getMonthValue();
        WorkloadDocument.YearSummary year = findOrCreateYear(document, yearValue);
        WorkloadDocument.MonthSummary month = findOrCreateMonth(year, monthValue);

        long updated = request.getActionType() == ActionType.ADD
                ? month.getSummaryDuration() + request.getDuration()
                : month.getSummaryDuration() - request.getDuration();

        if (updated > 0) {
            month.setSummaryDuration(updated);
        } else {
            year.getMonths().remove(month);
            if (year.getMonths().isEmpty()) {
                document.getYears().remove(year);
            }
        }

        workloadRepository.save(document);
        log.debug("Applied {} of {} minutes for username={} {}/{}",
                request.getActionType(), request.getDuration(), request.getUserName(), monthValue, yearValue);
    }

    public WorkloadSummaryResponse getSummary(String username) {
        WorkloadDocument document = workloadRepository.findById(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No workload recorded for trainer: " + username));

        List<YearSummary> years = document.getYears().stream()
                .map(year -> new YearSummary(
                        year.getYear(),
                        year.getMonths().stream()
                                .map(month -> new MonthSummary(Month.of(month.getMonth()), month.getSummaryDuration()))
                                .toList()))
                .toList();

        return new WorkloadSummaryResponse(document.getUserName(), document.getFirstName(),
                document.getLastName(), document.getActive(), years);
    }

    private WorkloadDocument newDocument(String userName) {
        WorkloadDocument document = new WorkloadDocument();
        document.setUserName(userName);
        document.setYears(new ArrayList<>());
        return document;
    }

    private WorkloadDocument.YearSummary findOrCreateYear(WorkloadDocument document, int yearValue) {
        if (document.getYears() == null) {
            document.setYears(new ArrayList<>());
        }
        return document.getYears().stream()
                .filter(year -> year.getYear() == yearValue)
                .findFirst()
                .orElseGet(() -> {
                    WorkloadDocument.YearSummary created =
                            new WorkloadDocument.YearSummary(yearValue, new ArrayList<>());
                    document.getYears().add(created);
                    return created;
                });
    }

    private WorkloadDocument.MonthSummary findOrCreateMonth(WorkloadDocument.YearSummary year, int monthValue) {
        if (year.getMonths() == null) {
            year.setMonths(new ArrayList<>());
        }
        return year.getMonths().stream()
                .filter(month -> month.getMonth() == monthValue)
                .findFirst()
                .orElseGet(() -> {
                    WorkloadDocument.MonthSummary created =
                            new WorkloadDocument.MonthSummary(monthValue, 0L);
                    year.getMonths().add(created);
                    return created;
                });
    }
}
