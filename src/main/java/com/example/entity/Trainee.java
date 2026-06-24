package com.example.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
public class Trainee extends User {
    private LocalDateTime dateOfBirth;
    private String address;
}
