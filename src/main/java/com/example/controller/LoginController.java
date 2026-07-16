package com.example.controller;

import com.example.dto.ChangeLoginRequest;
import com.example.security.Credentials;
import com.example.service.impl.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/login")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Login", description = "Authentication and password change")
public class LoginController {
    private final AuthenticationService authenticationService;

    @GetMapping
    @Operation(summary = "Verify username and password (200 OK if they match)")
    public void login(Credentials credentials) {
        log.info("REST login username={}", credentials.username());
        authenticationService.authenticate(credentials.username(), credentials.password());
    }

    @PutMapping
    @Operation(summary = "Change the authenticated user's password")
    public void changeLogin(Credentials credentials, @Valid @RequestBody ChangeLoginRequest request) {
        log.info("REST change login for username={}", credentials.username());
        authenticationService.changePassword(
                credentials.username(), credentials.password(), request.getNewPassword());
    }
}
