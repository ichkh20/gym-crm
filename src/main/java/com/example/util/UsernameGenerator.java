package com.example.util;

import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class UsernameGenerator {

    public String generate(String firstName,
                                   String lastName,
                                   Set<String> userNames) {
        String username = firstName + "." + lastName;
        if (!userNames.contains(username)) {
            return username;
        }
        int suffix = 1;
        while (userNames.contains(username + suffix)) {
            suffix++;
        }
        return username + suffix;
    }
}
