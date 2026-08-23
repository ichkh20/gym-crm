package com.example.workloadmicroservice.repository;

import com.example.workloadmicroservice.document.WorkloadDocument;
import com.example.workloadmicroservice.dto.WorkloadRequest;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse;
import com.example.workloadmicroservice.entity.ActionType;
import com.example.workloadmicroservice.service.WorkloadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.data.mongodb.uri=mongodb://localhost:27017/workload_it",
        "spring.data.mongodb.auto-index-creation=true"
})
class WorkloadPersistenceIntegrationTest {

    @Autowired
    private WorkloadService workloadService;
    @Autowired
    private WorkloadRepository workloadRepository;
    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void clean() {
        workloadRepository.deleteAll();
    }

    private WorkloadRequest request(long duration, ActionType action) {
        return new WorkloadRequest("Anna.Smith", "Anna", "Smith", true,
                LocalDate.of(2026, 8, 1), duration, action);
    }

    @Test
    void applyPersistsAndAccumulatesInMongo() {
        workloadService.apply(request(60, ActionType.ADD));
        workloadService.apply(request(30, ActionType.ADD));

        WorkloadSummaryResponse summary = workloadService.getSummary("Anna.Smith");
        WorkloadSummaryResponse.MonthSummary month = summary.getYears().get(0).getMonths().get(0);
        assertEquals(Month.AUGUST, month.getMonth());
        assertEquals(90, month.getSummaryDuration());
    }

    @Test
    void findByFirstNameAndLastNameReturnsTrainer() {
        workloadService.apply(request(60, ActionType.ADD));

        List<WorkloadDocument> found = workloadRepository.findByFirstNameAndLastName("Anna", "Smith");

        assertEquals(1, found.size());
        assertEquals("Anna.Smith", found.get(0).getUserName());
    }

    @Test
    void compoundNameIndexIsCreated() {
        boolean exists = mongoTemplate.indexOps(WorkloadDocument.class).getIndexInfo().stream()
                .anyMatch(index -> "name_idx".equals(index.getName()));
        assertTrue(exists, "expected compound index 'name_idx' on firstName+lastName");
    }
}
