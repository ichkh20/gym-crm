package com.example.workload;

import com.example.entity.Trainer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkloadMessageSender {

    public static final String QUEUE = "workload.queue";
    private static final String TRANSACTION_ID = "transactionId";

    private final JmsTemplate jmsTemplate;

    public void send(Trainer trainer, LocalDate date, long duration, ActionType actionType) {
        send(WorkloadRequest.builder()
                .userName(trainer.getUser().getUserName())
                .firstName(trainer.getUser().getFirstName())
                .lastName(trainer.getUser().getLastName())
                .active(Boolean.TRUE.equals(trainer.getUser().getIsActive()))
                .trainingDate(date)
                .duration(duration)
                .actionType(actionType)
                .build());
    }

    public void send(WorkloadRequest request) {
        String transactionId = MDC.get(TRANSACTION_ID);
        jmsTemplate.convertAndSend(QUEUE, request, message -> {
            if (transactionId != null) {
                message.setStringProperty(TRANSACTION_ID, transactionId);
            }
            return message;
        });
        log.info("Sent workload message: username={} action={} date={} duration={}",
                request.getUserName(), request.getActionType(),
                request.getTrainingDate(), request.getDuration());
    }
}
