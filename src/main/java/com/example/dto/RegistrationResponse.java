package com.example.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class RegistrationResponse {
    private final String username;
    private final String password;
    private final String token;
}
