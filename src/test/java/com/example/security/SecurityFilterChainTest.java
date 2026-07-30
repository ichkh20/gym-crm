package com.example.security;

import com.example.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SecurityFilterChainTest.TestApi.class)
@Import({SecurityConfig.class, JwtService.class, TokenBlacklist.class, JwtLogoutHandler.class,
        SecurityFilterChainTest.TestApi.class})
class SecurityFilterChainTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;
    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void unauthenticatedProtectedRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/protected"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registrationEndpointIsPublic() throws Exception {
        mockMvc.perform(post("/api/trainees"))
                .andExpect(status().isOk());
    }

    @Test
    void corsPreflightIsAllowed() throws Exception {
        mockMvc.perform(options("/api/login")
                        .header("Origin", "http://example.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "*"));
    }

    @Test
    void invalidTokenIsRejected() throws Exception {
        mockMvc.perform(get("/api/protected").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validTokenReachesProtectedEndpoint() throws Exception {
        String token = jwtService.generateToken("John.Doe");

        mockMvc.perform(get("/api/protected").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("pong"));
    }

    @Test
    void logoutRevokesTokenSoItNoLongerAuthenticates() throws Exception {
        String token = jwtService.generateToken("Logout.User");
        String bearer = "Bearer " + token;

        mockMvc.perform(get("/api/protected").header("Authorization", bearer))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/logout").header("Authorization", bearer))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/protected").header("Authorization", bearer))
                .andExpect(status().isUnauthorized());
    }

    @RestController
    static class TestApi {
        @GetMapping("/api/protected")
        String protectedPing() {
            return "pong";
        }

        @PostMapping("/api/trainees")
        String register() {
            return "created";
        }
    }
}
