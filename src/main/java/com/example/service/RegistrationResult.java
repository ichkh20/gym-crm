package com.example.service;

public record RegistrationResult<T>(T entity, String rawPassword) {
}
