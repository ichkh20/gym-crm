package com.example.util;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordGeneratorTest {

    private final PasswordGenerator passwordGenerator = new PasswordGenerator();

    @Test
    void generatedPasswordIsOfLength10(){
        for (int i = 0; i < 10; i++){
            String password = passwordGenerator.generate();
            assertEquals(10, password.length());
        }
    }

    @Test
    void generatedPasswordContainsOnlyCharacters(){
        for (int i = 0; i < 100; i++){
            String password = passwordGenerator.generate();
            assertTrue(password.matches("[A-Za-z0-9]+"));
        }

    }
}
