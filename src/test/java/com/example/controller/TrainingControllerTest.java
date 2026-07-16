package com.example.controller;

import com.example.exception.GlobalExceptionHandler;
import com.example.security.CredentialsArgumentResolver;
import com.example.service.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.Base64;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TrainingControllerTest {

    @Mock
    private TrainingService trainingService;

    private MockMvc mockMvc;
    private final String auth = "Basic " + Base64.getEncoder().encodeToString("John.Doe:pass".getBytes());

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new TrainingController(trainingService))
                .setCustomArgumentResolvers(new CredentialsArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void addTrainingBlankNameReturns400() throws Exception {
        mockMvc.perform(post("/api/trainings").header("Authorization", auth)
                        .contentType("application/json")
                        .content("{\"traineeUsername\":\"John.Doe\",\"trainerUsername\":\"Anna.Smith\","
                                + "\"trainingName\":\"\",\"trainingDate\":\"2026-03-01\",\"duration\":60}"))
                .andExpect(status().isBadRequest());
    }
}
