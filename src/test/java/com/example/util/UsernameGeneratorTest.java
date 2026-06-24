package com.example.util;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UsernameGeneratorTest {
    private final UsernameGenerator usernameGenerator = new UsernameGenerator();

    @Test
    void checkUniqueGeneration() {
        String firstName = "John", lastName = "Doe";
        Set<String> usernames = new HashSet<>();
        String username = usernameGenerator.generate(firstName,lastName, usernames);
        assertEquals("John.Doe", username);
    }

    @Test
    void checkOneCollision() {
        String firstName = "John", lastName = "Doe";
        Set<String> usernames = Set.of("John.Doe");
        String username = usernameGenerator.generate(firstName,lastName, usernames);
        assertEquals("John.Doe1", username);
    }

    @Test
    void checkTwoCollisions() {
        String firstName = "John", lastName = "Doe";
        Set<String> usernames = Set.of("John.Doe", "John.Doe1");
        String username = usernameGenerator.generate(firstName,lastName, usernames);
        assertEquals("John.Doe2", username);
    }
}
