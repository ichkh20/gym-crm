package com.example.workload;

import com.example.entity.Trainer;
import com.example.entity.User;
import jakarta.jms.Message;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessagePostProcessor;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkloadMessageSenderTest {

    @Mock
    private JmsTemplate jmsTemplate;
    @InjectMocks
    private WorkloadMessageSender sender;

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
    void sendPublishesRequestToQueue() {
        WorkloadRequest req = request();

        sender.send(req);

        verify(jmsTemplate).convertAndSend(eq(WorkloadMessageSender.QUEUE), eq(req), any(MessagePostProcessor.class));
    }

    @Test
    void trainerOverloadBuildsAndSendsRequest() {
        sender.send(trainer("Anna.Smith"), LocalDate.of(2026, 2, 1), 45L, ActionType.DELETE);

        ArgumentCaptor<Object> payload = ArgumentCaptor.forClass(Object.class);
        verify(jmsTemplate).convertAndSend(eq(WorkloadMessageSender.QUEUE), payload.capture(),
                any(MessagePostProcessor.class));
        WorkloadRequest sent = (WorkloadRequest) payload.getValue();
        assertEquals("Anna.Smith", sent.getUserName());
        assertEquals(ActionType.DELETE, sent.getActionType());
        assertEquals(45L, sent.getDuration());
    }

    @Test
    void postProcessorSetsTransactionIdProperty() throws Exception {
        MDC.put("transactionId", "tx-123");
        try {
            sender.send(request());

            ArgumentCaptor<MessagePostProcessor> captor = ArgumentCaptor.forClass(MessagePostProcessor.class);
            verify(jmsTemplate).convertAndSend(eq(WorkloadMessageSender.QUEUE), any(), captor.capture());
            Message message = org.mockito.Mockito.mock(Message.class);
            captor.getValue().postProcessMessage(message);
            verify(message).setStringProperty("transactionId", "tx-123");
        } finally {
            MDC.remove("transactionId");
        }
    }
}
