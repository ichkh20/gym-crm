package com.example.controller;

import com.example.exception.GlobalExceptionHandler;
import com.example.security.JwtService;
import com.example.service.impl.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LoginControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationService authenticationService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new LoginController(authenticationManager, jwtService, authenticationService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void loginValidReturnsToken() throws Exception {
        when(jwtService.generateToken("John.Doe")).thenReturn("tok");

        mockMvc.perform(post("/api/login").contentType("application/json")
                        .content("{\"username\":\"John.Doe\",\"password\":\"pass\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("tok"));

        verify(authenticationManager).authenticate(any());
    }

    @Test
    void loginWrongPasswordReturns401() throws Exception {
        doThrow(new BadCredentialsException("bad")).when(authenticationManager).authenticate(any());

        mockMvc.perform(post("/api/login").contentType("application/json")
                        .content("{\"username\":\"John.Doe\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changeLoginDelegatesUsingAuthenticatedUser() throws Exception {
        mockMvc.perform(put("/api/login").principal(() -> "John.Doe")
                        .contentType("application/json")
                        .content("{\"oldPassword\":\"pass\",\"newPassword\":\"newSecret\"}"))
                .andExpect(status().isOk());

        verify(authenticationService).changePassword("John.Doe", "pass", "newSecret");
    }
}
