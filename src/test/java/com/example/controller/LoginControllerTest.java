package com.example.controller;

import com.example.exception.AuthenticationException;
import com.example.exception.GlobalExceptionHandler;
import com.example.security.CredentialsArgumentResolver;
import com.example.service.impl.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Base64;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LoginControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    private MockMvc mockMvc;
    private final String auth = "Basic " + Base64.getEncoder().encodeToString("John.Doe:pass".getBytes());

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(new LoginController(authenticationService))
                .setCustomArgumentResolvers(new CredentialsArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void loginValidReturns200() throws Exception {
        mockMvc.perform(get("/api/login").header("Authorization", auth))
                .andExpect(status().isOk());
        verify(authenticationService).authenticate("John.Doe", "pass");
    }

    @Test
    void loginWrongPasswordReturns401() throws Exception {
        doThrow(new AuthenticationException("bad")).when(authenticationService).authenticate(any(), any());
        mockMvc.perform(get("/api/login").header("Authorization", auth))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changeLoginReturns200AndDelegates() throws Exception {
        mockMvc.perform(put("/api/login").header("Authorization", auth)
                        .contentType("application/json").content("{\"newPassword\":\"newSecret\"}"))
                .andExpect(status().isOk());
        verify(authenticationService).changePassword(eq("John.Doe"), eq("pass"), eq("newSecret"));
    }
}
