package com.example.workloadmicroservice.listener;

import com.example.workloadmicroservice.config.JmsConfig;
import com.example.workloadmicroservice.dto.WorkloadRequest;
import com.example.workloadmicroservice.entity.ActionType;
import com.example.workloadmicroservice.service.WorkloadService;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.jms.core.JmsTemplate;

import java.time.LocalDate;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class WorkloadListenerTest {

    @Mock
    private WorkloadService workloadService;
    @Mock
    private JmsTemplate jmsTemplate;

    private ValidatorFactory validatorFactory;
    private WorkloadListener listener;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        validatorFactory = Validation.buildDefaultValidatorFactory();
        Validator validator = validatorFactory.getValidator();
        listener = new WorkloadListener(workloadService, validator, jmsTemplate);
    }

    @AfterEach
    void tearDown() throws Exception {
        validatorFactory.close();
        mocks.close();
    }

    private WorkloadRequest valid() {
        return new WorkloadRequest("Anna.Smith", "Anna", "Smith", true,
                LocalDate.of(2026, 1, 1), 60L, ActionType.ADD);
    }

    @Test
    void validMessageIsApplied() {
        WorkloadRequest request = valid();

        listener.onMessage(request, "tx-1");

        verify(workloadService).apply(request);
        verify(jmsTemplate, never()).convertAndSend(JmsConfig.DLQ, request);
    }

    @Test
    void invalidMessageIsRoutedToDlq() {
        WorkloadRequest invalid = valid();
        invalid.setUserName("");

        listener.onMessage(invalid, "tx-2");

        verify(jmsTemplate).convertAndSend(JmsConfig.DLQ, invalid);
        verify(workloadService, never()).apply(invalid);
    }
}
