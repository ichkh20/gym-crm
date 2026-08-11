package com.example.workloadmicroservice.controller;

import com.example.workloadmicroservice.dto.WorkloadSummaryResponse;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse.MonthSummary;
import com.example.workloadmicroservice.dto.WorkloadSummaryResponse.YearSummary;
import com.example.workloadmicroservice.exception.GlobalExceptionHandler;
import com.example.workloadmicroservice.security.JwtService;
import com.example.workloadmicroservice.security.SecurityConfig;
import com.example.workloadmicroservice.service.WorkloadService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.SecretKey;
import java.time.Month;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WorkloadController.class)
@Import({SecurityConfig.class, JwtService.class, GlobalExceptionHandler.class})
class WorkloadControllerTest {

    private static final String SECRET = "afLUfy5/Z+BfGcyDNlwe63lV26ZWvjGgXk3bE6H8nnQ=";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private WorkloadService workloadService;

    private String bearer(String subject) {
        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET));
        Date now = new Date();
        String token = Jwts.builder()
                .subject(subject)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + 3_600_000L))
                .signWith(key)
                .compact();
        return "Bearer " + token;
    }

    private static final String VALID_BODY = """
            {"userName":"Anna.Smith","firstName":"Anna","lastName":"Smith","active":true,
             "trainingDate":"2026-08-01","duration":60,"actionType":"ADD"}""";

    @Test
    void postWithoutTokenReturns401() throws Exception {
        mockMvc.perform(post("/api/workload").contentType("application/json").content(VALID_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void postWithValidTokenAppliesAndReturns200() throws Exception {
        mockMvc.perform(post("/api/workload")
                        .header("Authorization", bearer("Anna.Smith"))
                        .contentType("application/json").content(VALID_BODY))
                .andExpect(status().isOk());

        verify(workloadService).apply(any());
    }

    @Test
    void postInvalidBodyReturns400() throws Exception {
        String invalid = """
                {"userName":"","active":true,"trainingDate":"2026-08-01","duration":60,"actionType":"ADD"}""";
        mockMvc.perform(post("/api/workload")
                        .header("Authorization", bearer("Anna.Smith"))
                        .contentType("application/json").content(invalid))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getReturnsSummary() throws Exception {
        WorkloadSummaryResponse summary = new WorkloadSummaryResponse(
                "Anna.Smith", "Anna", "Smith", true,
                List.of(new YearSummary(2026, List.of(new MonthSummary(Month.AUGUST, 60L)))));
        when(workloadService.getSummary("Anna.Smith")).thenReturn(summary);

        mockMvc.perform(get("/api/workload/Anna.Smith").header("Authorization", bearer("Anna.Smith")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("Anna.Smith"))
                .andExpect(jsonPath("$.years[0].year").value(2026))
                .andExpect(jsonPath("$.years[0].months[0].summaryDuration").value(60));
    }

    @Test
    void unexpectedErrorReturnsCleanBodyNotStacktrace() throws Exception {
        doThrow(new RuntimeException("boom")).when(workloadService).apply(any());

        mockMvc.perform(post("/api/workload")
                        .header("Authorization", bearer("Anna.Smith"))
                        .contentType("application/json").content(VALID_BODY))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Internal server error"));
    }

    @Test
    void getUnknownTrainerReturns404() throws Exception {
        when(workloadService.getSummary("Ghost.User"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "No workload recorded"));

        mockMvc.perform(get("/api/workload/Ghost.User").header("Authorization", bearer("Anna.Smith")))
                .andExpect(status().isNotFound());
    }
}
