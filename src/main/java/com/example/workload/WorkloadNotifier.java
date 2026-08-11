package com.example.workload;

import com.example.entity.Trainer;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;

@Service
@Slf4j
public class WorkloadNotifier {

    private static final String TRANSACTION_ID = "transactionId";

    private final WorkloadClient workloadClient;
    private final CircuitBreaker circuitBreaker;

    public WorkloadNotifier(WorkloadClient workloadClient, CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
        this.workloadClient = workloadClient;
        this.circuitBreaker = circuitBreakerFactory.create("workloadService");
    }

    public void notify(Trainer trainer, LocalDate date, long duration, ActionType actionType) {
        notify(WorkloadRequest.builder()
                .userName(trainer.getUser().getUserName())
                .firstName(trainer.getUser().getFirstName())
                .lastName(trainer.getUser().getLastName())
                .active(Boolean.TRUE.equals(trainer.getUser().getIsActive()))
                .trainingDate(date)
                .duration(duration)
                .actionType(actionType)
                .build());
    }

    public void notify(WorkloadRequest request) {
        String authorization = currentAuthorization();
        String transactionId = MDC.get(TRANSACTION_ID);

        circuitBreaker.run(
                () -> {
                    workloadClient.updateWorkload(request, authorization, transactionId);
                    log.info("Notified workload service: username={} action={} date={} duration={}",
                            request.getUserName(), request.getActionType(),
                            request.getTrainingDate(), request.getDuration());
                    return null;
                },
                throwable -> {
                    log.warn("Workload service unavailable ({}), skipping {} for username={}",
                            throwable.getClass().getSimpleName(), request.getActionType(), request.getUserName());
                    return null;
                });
    }

    private String currentAuthorization() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest().getHeader("Authorization");
        }
        return null;
    }
}
