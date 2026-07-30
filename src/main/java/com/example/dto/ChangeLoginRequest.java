package com.example.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangeLoginRequest {
    @NotBlank
    private String oldPassword;
    @NotBlank
    private String newPassword;
}
