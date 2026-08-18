package com.example.workloadmicroservice.listener;

import com.example.workloadmicroservice.config.JmsConfig;
import com.example.workloadmicroservice.dto.WorkloadRequest;
import com.example.workloadmicroservice.service.WorkloadService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class WorkloadListener {

    private static final String TRANSACTION_ID = "transactionId";

    private final WorkloadService workloadService;
    private final Validator validator;
    private final JmsTemplate jmsTemplate;

    @JmsListener(destination = JmsConfig.QUEUE)
    public void onMessage(WorkloadRequest request,
                          @Header(name = TRANSACTION_ID, required = false) String transactionId) {
        MDC.put(TRANSACTION_ID, transactionId != null ? transactionId : "");
        try {
            log.info("Received workload message: username={} action={} date={} duration={}",
                    request.getUserName(), request.getActionType(),
                    request.getTrainingDate(), request.getDuration());

            Set<ConstraintViolation<WorkloadRequest>> violations = validator.validate(request);
            if (!violations.isEmpty()) {
                String details = violations.stream()
                        .map(v -> v.getPropertyPath() + " " + v.getMessage())
                        .collect(Collectors.joining("; "));
                log.warn("Invalid workload message, routing to DLQ: {}", details);
                jmsTemplate.convertAndSend(JmsConfig.DLQ, request);
                return;
            }

            workloadService.apply(request);
        } finally {
            MDC.remove(TRANSACTION_ID);
        }
    }
}
