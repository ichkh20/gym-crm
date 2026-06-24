package com.example.dao;

import com.example.entity.Training;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrainingDaoTest {

    private TrainingDao trainingDao;

    @BeforeEach
    void setUp() {
        trainingDao = new TrainingDao();
        trainingDao.setTrainingStorage(new HashMap<>());
    }

    @Test
    void addStoresAndFindByIdReturnsTraining() {
        Training training = new Training();
        training.setId(1L);

        trainingDao.add(training);

        assertEquals(Optional.of(training), trainingDao.findById(1L));
    }

    @Test
    void findByIdReturnsEmptyWhenAbsent() {
        assertTrue(trainingDao.findById(2L).isEmpty());
    }

    @Test
    void findAllReturnsAllTrainings() {
        Training t1 = new Training();
        t1.setId(1L);
        Training t2 = new Training();
        t2.setId(2L);
        trainingDao.add(t1);
        trainingDao.add(t2);

        assertEquals(2, trainingDao.findAll().size());
    }
}
