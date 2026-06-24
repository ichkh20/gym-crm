package com.example.entity;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public abstract class User {
    private Long id;
    private String firstName;
    private String lastName;
    private String userName;
    @ToString.Exclude
    private String password;
    private Boolean isActive;
}
