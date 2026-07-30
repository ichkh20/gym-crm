package com.example.controller;

import com.example.dto.ChangeLoginRequest;
import com.example.dto.LoginRequest;
import com.example.dto.TokenResponse;
import com.example.security.JwtService;
import com.example.service.impl.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/login")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Login", description = "Authentication and password change")
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuthenticationService authenticationService;

    @PostMapping
    @Operation(summary = "Authenticate with username and password, returning a JWT bearer token")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        log.info("REST login username={}", request.getUsername());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        return new TokenResponse(jwtService.generateToken(request.getUsername()));
    }

    @PutMapping
    @Operation(summary = "Change the authenticated user's password")
    public void changeLogin(@Valid @RequestBody ChangeLoginRequest request, Principal principal) {
        log.info("REST change login for username={}", principal.getName());
        authenticationService.changePassword(
                principal.getName(), request.getOldPassword(), request.getNewPassword());
    }
}
