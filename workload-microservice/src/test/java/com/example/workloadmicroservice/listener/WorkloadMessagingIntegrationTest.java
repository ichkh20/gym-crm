package com.example.workloadmicroservice.listener;

import com.example.workloadmicroservice.config.JmsConfig;
import com.example.workloadmicroservice.dto.WorkloadRequest;
import com.example.workloadmicroservice.entity.ActionType;
import com.example.workloadmicroservice.service.WorkloadService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Duration;
import java.time.LocalDate;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@SpringBootTest(properties = {
        "spring.activemq.broker-url=vm://workload-it?broker.persistent=false&broker.useJmx=false",
        "spring.jms.listener.auto-startup=true"
})
class WorkloadMessagingIntegrationTest {

    @Autowired
    private JmsTemplate jmsTemplate;
    @MockitoBean
    private WorkloadService workloadService;

    @Test
    void messageSentToQueueIsConsumedAndDeserialized() {
        WorkloadRequest request = new WorkloadRequest(
                "Anna.Smith", "Anna", "Smith", true, LocalDate.of(2026, 8, 1), 90L, ActionType.ADD);

        jmsTemplate.convertAndSend(JmsConfig.QUEUE, request);

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            ArgumentCaptor<WorkloadRequest> captor = ArgumentCaptor.forClass(WorkloadRequest.class);
            verify(workloadService).apply(captor.capture());
            WorkloadRequest received = captor.getValue();
            assertEquals("Anna.Smith", received.getUserName());
            assertEquals(90L, received.getDuration());
            assertEquals(ActionType.ADD, received.getActionType());
        });
    }
}
