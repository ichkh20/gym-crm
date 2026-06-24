package com.example.config;

import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StorageInitializerTest {

    private final StorageInitializer initializer = new StorageInitializer("test-storage-data.json");

    @Test
    void fillTraineeStorage() {
        Map<Long, Trainee> storage = new HashMap<>();

        initializer.postProcessAfterInitialization(storage, "traineeStorage");

        assertEquals(1, storage.size());
        assertEquals("Test.Trainee", storage.get(1L).getUserName());
    }

    @Test
    void fillTrainerStorage() {
        Map<Long, Trainer> storage = new HashMap<>();

        initializer.postProcessAfterInitialization(storage, "trainerStorage");

        assertEquals(1, storage.size());
        assertEquals("Test.Trainer", storage.get(1L).getUserName());
    }

    @Test
    void fillTrainingStorage() {
        Map<Long, Training> storage = new HashMap<>();

        initializer.postProcessAfterInitialization(storage, "trainingStorage");

        assertEquals(1, storage.size());
        assertEquals("Test Training", storage.get(1L).getName());
    }

    @Test
    void ignoresUnknownBean() {
        Map<Long, Trainee> storage = new HashMap<>();

        Object result = initializer.postProcessAfterInitialization(storage, "someOtherBean");

        assertTrue(storage.isEmpty());
        assertSame(storage, result);
    }

    @Test
    void throwsWhenFileMissing() {
        StorageInitializer badInitializer = new StorageInitializer("does-not-exist.json");

        assertThrows(IllegalStateException.class,
                () -> badInitializer.postProcessAfterInitialization(new HashMap<>(), "traineeStorage"));
    }
}
