package com.example.workloadmicroservice.service;

import com.example.workloadmicroservice.dto.WorkloadRequest;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse.MonthSummary;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse.YearSummary;
import com.example.workloadmicroservice.entity.ActionType;
import com.example.workloadmicroservice.repository.WorkloadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.Month;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkloadServiceTest {

    private WorkloadService service;

    @BeforeEach
    void setUp() {
        service = new WorkloadService(new WorkloadRepository());
    }

    private WorkloadRequest request(String username, LocalDate date, long duration, ActionType action) {
        return new WorkloadRequest(username, "Anna", "Smith", true, date, duration, action);
    }

    private long minutes(WorkloadSummaryResponse summary, int year, Month month) {
        return summary.getYears().stream()
                .filter(y -> y.getYear() == year)
                .findFirst()
                .flatMap(y -> y.getMonths().stream().filter(m -> m.getMonth() == month).findFirst())
                .map(MonthSummary::getSummaryDuration)
                .orElse(0L);
    }

    @Test
    void addAccumulatesWithinSameMonth() {
        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 10), 60, ActionType.ADD));
        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 20), 30, ActionType.ADD));

        assertEquals(90, minutes(service.getSummary("Anna.Smith"), 2026, Month.JANUARY));
    }

    @Test
    void addKeepsMonthsAndYearsSeparate() {
        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 10), 60, ActionType.ADD));
        service.apply(request("Anna.Smith", LocalDate.of(2026, 2, 10), 45, ActionType.ADD));
        service.apply(request("Anna.Smith", LocalDate.of(2027, 1, 10), 15, ActionType.ADD));

        WorkloadSummaryResponse summary = service.getSummary("Anna.Smith");
        assertEquals(60, minutes(summary, 2026, Month.JANUARY));
        assertEquals(45, minutes(summary, 2026, Month.FEBRUARY));
        assertEquals(15, minutes(summary, 2027, Month.JANUARY));
    }

    @Test
    void deleteSubtractsFromMonth() {
        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 10), 60, ActionType.ADD));
        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 20), 20, ActionType.DELETE));

        assertEquals(40, minutes(service.getSummary("Anna.Smith"), 2026, Month.JANUARY));
    }

    @Test
    void deleteToZeroRemovesTheMonthAndYear() {
        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 10), 60, ActionType.ADD));
        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 20), 60, ActionType.DELETE));

        assertTrue(service.getSummary("Anna.Smith").getYears().isEmpty());
    }

    @Test
    void deleteBelowZeroFloorsAtEmpty() {
        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 10), 30, ActionType.ADD));
        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 20), 60, ActionType.DELETE));

        assertEquals(0, minutes(service.getSummary("Anna.Smith"), 2026, Month.JANUARY));
        assertTrue(service.getSummary("Anna.Smith").getYears().isEmpty());
    }

    @Test
    void summaryCarriesLatestTrainerIdentity() {
        service.apply(new WorkloadRequest("Anna.Smith", "Annie", "Smithson", false,
                LocalDate.of(2026, 3, 1), 60L, ActionType.ADD));

        WorkloadSummaryResponse summary = service.getSummary("Anna.Smith");
        assertEquals("Anna.Smith", summary.getUserName());
        assertEquals("Annie", summary.getFirstName());
        assertEquals("Smithson", summary.getLastName());
        assertEquals(false, summary.getActive());
    }

    @Test
    void getSummaryUnknownTrainerThrowsNotFound() {
        assertThrows(ResponseStatusException.class, () -> service.getSummary("Ghost.User"));
    }
}
