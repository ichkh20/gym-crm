package com.example.workloadmicroservice.cucumber;

import com.example.workloadmicroservice.config.JmsConfig;
import com.example.workloadmicroservice.repository.WorkloadRepository;
import io.cucumber.java.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.core.JmsTemplate;

public class Hooks {

    @Autowired
    private WorkloadRepository workloadRepository;
    @Autowired
    private JmsTemplate jmsTemplate;

    @Before
    public void resetState() {
        workloadRepository.deleteAll();
        while (jmsTemplate.receive(JmsConfig.DLQ) != null) {
            // drain any dead-letter messages left by a previous scenario
        }
    }
}
