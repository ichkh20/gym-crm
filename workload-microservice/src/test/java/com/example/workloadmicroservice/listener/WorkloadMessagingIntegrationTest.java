package com.example.workloadmicroservice.listener;

import com.example.workloadmicroservice.config.JmsConfig;
import com.example.workloadmicroservice.dto.WorkloadRequest;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse;
import com.example.workloadmicroservice.entity.ActionType;
import com.example.workloadmicroservice.service.WorkloadService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jms.core.JmsTemplate;

import java.time.Duration;
import java.time.LocalDate;
import java.time.Month;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.activemq.broker-url=vm://workload-it?broker.persistent=false&broker.useJmx=false",
        "spring.jms.listener.auto-startup=true"
})
class WorkloadMessagingIntegrationTest {

    @Autowired
    private JmsTemplate jmsTemplate;
    @Autowired
    private WorkloadService workloadService;

    @Test
    void messageSentToQueueIsConsumedAndApplied() {
        WorkloadRequest request = new WorkloadRequest(
                "Anna.Smith", "Anna", "Smith", true, LocalDate.of(2026, 8, 1), 90L, ActionType.ADD);

        jmsTemplate.convertAndSend(JmsConfig.QUEUE, request);

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            WorkloadSummaryResponse summary = workloadService.getSummary("Anna.Smith");
            WorkloadSummaryResponse.MonthSummary month = summary.getYears().stream()
                    .filter(y -> y.getYear() == 2026).findFirst().orElseThrow()
                    .getMonths().stream().filter(m -> m.getMonth() == Month.AUGUST).findFirst().orElseThrow();
            assertEquals(90L, month.getSummaryDuration());
        });
    }
}
