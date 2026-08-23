package com.example.workloadmicroservice.service;

import com.example.workloadmicroservice.document.WorkloadDocument;
import com.example.workloadmicroservice.dto.WorkloadRequest;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse;
import com.example.workloadmicroservice.entity.ActionType;
import com.example.workloadmicroservice.repository.WorkloadRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkloadServiceTest {

    @Mock
    private WorkloadRepository workloadRepository;
    @InjectMocks
    private WorkloadService service;

    private WorkloadRequest request(String username, LocalDate date, long duration, ActionType action) {
        return new WorkloadRequest(username, "Anna", "Smith", true, date, duration, action);
    }

    private WorkloadDocument documentWith(String username, int year, int month, long duration) {
        WorkloadDocument.MonthSummary monthSummary = new WorkloadDocument.MonthSummary(month, duration);
        WorkloadDocument.YearSummary yearSummary =
                new WorkloadDocument.YearSummary(year, new ArrayList<>(List.of(monthSummary)));
        return new WorkloadDocument(username, "Anna", "Smith", true, new ArrayList<>(List.of(yearSummary)));
    }

    private long minutes(WorkloadDocument document, int year, int month) {
        return document.getYears().stream()
                .filter(y -> y.getYear() == year).findFirst()
                .flatMap(y -> y.getMonths().stream().filter(m -> m.getMonth() == month).findFirst())
                .map(WorkloadDocument.MonthSummary::getSummaryDuration)
                .orElse(0L);
    }

    private WorkloadDocument saved() {
        ArgumentCaptor<WorkloadDocument> captor = ArgumentCaptor.forClass(WorkloadDocument.class);
        verify(workloadRepository).save(captor.capture());
        return captor.getValue();
    }

    @Test
    void createsNewDocumentWhenAbsent() {
        when(workloadRepository.findById("Anna.Smith")).thenReturn(Optional.empty());

        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 10), 60, ActionType.ADD));

        WorkloadDocument doc = saved();
        assertEquals("Anna.Smith", doc.getUserName());
        assertEquals("Anna", doc.getFirstName());
        assertEquals(60, minutes(doc, 2026, 1));
    }

    @Test
    void accumulatesOntoExistingMonth() {
        when(workloadRepository.findById("Anna.Smith"))
                .thenReturn(Optional.of(documentWith("Anna.Smith", 2026, 1, 60)));

        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 20), 30, ActionType.ADD));

        assertEquals(90, minutes(saved(), 2026, 1));
    }

    @Test
    void addsNewMonthToExistingTrainer() {
        when(workloadRepository.findById("Anna.Smith"))
                .thenReturn(Optional.of(documentWith("Anna.Smith", 2026, 1, 60)));

        service.apply(request("Anna.Smith", LocalDate.of(2026, 2, 5), 45, ActionType.ADD));

        WorkloadDocument doc = saved();
        assertEquals(60, minutes(doc, 2026, 1));
        assertEquals(45, minutes(doc, 2026, 2));
    }

    @Test
    void deleteSubtractsFromMonth() {
        when(workloadRepository.findById("Anna.Smith"))
                .thenReturn(Optional.of(documentWith("Anna.Smith", 2026, 1, 60)));

        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 20), 20, ActionType.DELETE));

        assertEquals(40, minutes(saved(), 2026, 1));
    }

    @Test
    void deleteToZeroPrunesMonthAndYear() {
        when(workloadRepository.findById("Anna.Smith"))
                .thenReturn(Optional.of(documentWith("Anna.Smith", 2026, 1, 60)));

        service.apply(request("Anna.Smith", LocalDate.of(2026, 1, 20), 60, ActionType.DELETE));

        assertTrue(saved().getYears().isEmpty());
    }

    @Test
    void getSummaryMapsDocument() {
        when(workloadRepository.findById("Anna.Smith"))
                .thenReturn(Optional.of(documentWith("Anna.Smith", 2026, 8, 90)));

        WorkloadSummaryResponse summary = service.getSummary("Anna.Smith");

        assertEquals("Anna.Smith", summary.getUserName());
        WorkloadSummaryResponse.MonthSummary month = summary.getYears().get(0).getMonths().get(0);
        assertEquals(Month.AUGUST, month.getMonth());
        assertEquals(90, month.getSummaryDuration());
    }

    @Test
    void getSummaryUnknownTrainerThrowsNotFound() {
        when(workloadRepository.findById("Ghost.User")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.getSummary("Ghost.User"));
    }
}
