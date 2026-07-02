package com.example.util;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UsernameGeneratorTest {

    private final UsernameGenerator usernameGenerator = new UsernameGenerator();

    @Test
    void returnsBaseWhenNoCollision() {
        String username = usernameGenerator.generate("John", "Doe", name -> false);
        assertEquals("John.Doe", username);
    }

    @Test
    void appendsOneOnSingleCollision() {
        Predicate<String> taken = "John.Doe"::equals;
        String username = usernameGenerator.generate("John", "Doe", taken);
        assertEquals("John.Doe1", username);
    }

    @Test
    void appendsNextFreeSuffixOnMultipleCollisions() {
        Set<String> existing = Set.of("John.Doe", "John.Doe1");
        String username = usernameGenerator.generate("John", "Doe", existing::contains);
        assertEquals("John.Doe2", username);
    }
}
