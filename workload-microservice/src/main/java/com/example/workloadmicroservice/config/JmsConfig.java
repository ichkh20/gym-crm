package com.example.workloadmicroservice.config;

import com.example.workloadmicroservice.dto.WorkloadRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.support.converter.JacksonJsonMessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

@Configuration
public class JmsConfig {

    public static final String QUEUE = "workload.queue";
    public static final String DLQ = "workload.dlq";
    public static final String TYPE_ID = "workloadRequest";

    @Bean
    public MessageConverter jmsMessageConverter(JsonMapper jsonMapper) {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter(jsonMapper);
        converter.setTargetType(MessageType.TEXT);
        converter.setTypeIdPropertyName("_type");
        converter.setTypeIdMappings(Map.of(TYPE_ID, WorkloadRequest.class));
        return converter;
    }
}
