package com.example.util;

import org.springframework.stereotype.Component;

import java.util.function.Predicate;

@Component
public class UsernameGenerator {

    public String generate(String firstName, String lastName, Predicate<String> isTaken) {
        String base = firstName + "." + lastName;
        if (!isTaken.test(base)) {
            return base;
        }
        int suffix = 1;
        while (isTaken.test(base + suffix)) {
            suffix++;
        }
        return base + suffix;
    }
}
