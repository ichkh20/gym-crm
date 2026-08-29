package com.example.workloadmicroservice.cucumber;

import com.example.workloadmicroservice.config.JmsConfig;
import com.example.workloadmicroservice.document.WorkloadDocument;
import com.example.workloadmicroservice.dto.WorkloadRequest;
import com.example.workloadmicroservice.entity.ActionType;
import com.example.workloadmicroservice.repository.WorkloadRepository;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.core.JmsTemplate;

import java.time.Duration;
import java.time.LocalDate;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class WorkloadEventSteps {

    @Autowired
    private JmsTemplate jmsTemplate;
    @Autowired
    private WorkloadRepository workloadRepository;

    @When("a workload {word} event of {int} minutes for trainer {string} on {string} is published")
    public void aWorkloadEventIsPublished(String action, int minutes, String username, String date) {
        WorkloadRequest request = new WorkloadRequest(
                username, "Anna", "Smith", true, LocalDate.parse(date), (long) minutes, ActionType.valueOf(action));
        jmsTemplate.convertAndSend(JmsConfig.QUEUE, request);
    }

    @When("an invalid workload event with no username is published")
    public void anInvalidEventIsPublished() {
        WorkloadRequest request = new WorkloadRequest(
                null, "Anna", "Smith", true, LocalDate.of(2026, 8, 1), 60L, ActionType.ADD);
        jmsTemplate.convertAndSend(JmsConfig.QUEUE, request);
    }

    @Then("trainer {string} eventually has {int} minutes for {int}-{int}")
    public void trainerEventuallyHas(String username, int minutes, int year, int month) {
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            WorkloadDocument document = workloadRepository.findById(username).orElseThrow();
            long stored = document.getYears().stream()
                    .filter(y -> y.getYear() == year).findFirst().orElseThrow()
                    .getMonths().stream().filter(m -> m.getMonth() == month).findFirst().orElseThrow()
                    .getSummaryDuration();
            assertEquals(minutes, stored);
        });
    }

    @Then("a message is routed to the dead-letter queue")
    public void aMessageIsRoutedToTheDeadLetterQueue() {
        await().atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> assertNotNull(jmsTemplate.receive(JmsConfig.DLQ)));
    }

    @Then("no trainer workload is persisted")
    public void noTrainerWorkloadIsPersisted() {
        assertEquals(0, workloadRepository.count());
    }
}
