package com.example.workload;

import com.example.entity.Trainer;
import com.example.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;

import java.time.LocalDate;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkloadNotifierTest {

    @Mock
    private WorkloadClient workloadClient;
    @Mock
    private CircuitBreakerFactory<?, ?> circuitBreakerFactory;
    @Mock
    private CircuitBreaker circuitBreaker;

    private WorkloadNotifier notifier;

    @BeforeEach
    void setUp() {
        when(circuitBreakerFactory.create("workloadService")).thenReturn(circuitBreaker);
        notifier = new WorkloadNotifier(workloadClient, circuitBreakerFactory);
    }

    private WorkloadRequest request() {
        return WorkloadRequest.builder()
                .userName("Anna.Smith").firstName("Anna").lastName("Smith").active(true)
                .trainingDate(LocalDate.of(2026, 1, 1)).duration(60).actionType(ActionType.ADD)
                .build();
    }

    private Trainer trainer(String username) {
        User user = new User();
        user.setUserName(username);
        user.setFirstName("Anna");
        user.setLastName("Smith");
        user.setIsActive(true);
        Trainer trainer = new Trainer();
        trainer.setUser(user);
        return trainer;
    }

    @Test
    void notifyInvokesClientThroughCircuitBreaker() {
        when(circuitBreaker.run(any(), any())).thenAnswer(inv -> ((Supplier<?>) inv.getArgument(0)).get());

        notifier.notify(request());

        verify(workloadClient).updateWorkload(any(WorkloadRequest.class), any(), any());
    }

    @Test
    void fallbackSwallowsFailureAndDoesNotPropagate() {
        when(circuitBreaker.run(any(), any()))
                .thenAnswer(inv -> ((Function<Throwable, ?>) inv.getArgument(1)).apply(new RuntimeException("down")));

        assertDoesNotThrow(() -> notifier.notify(request()));
        verifyNoInteractions(workloadClient);
    }

    @Test
    void trainerOverloadMapsToRequest() {
        when(circuitBreaker.run(any(), any())).thenAnswer(inv -> ((Supplier<?>) inv.getArgument(0)).get());

        notifier.notify(trainer("Anna.Smith"), LocalDate.of(2026, 2, 1), 45L, ActionType.DELETE);

        ArgumentCaptor<WorkloadRequest> captor = ArgumentCaptor.forClass(WorkloadRequest.class);
        verify(workloadClient).updateWorkload(captor.capture(), any(), any());
        WorkloadRequest sent = captor.getValue();
        assertEquals("Anna.Smith", sent.getUserName());
        assertEquals(ActionType.DELETE, sent.getActionType());
        assertEquals(45L, sent.getDuration());
    }
}
