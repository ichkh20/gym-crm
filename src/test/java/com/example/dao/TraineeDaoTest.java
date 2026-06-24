package com.example.dao;

import com.example.entity.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraineeDaoTest {

    private TraineeDao traineeDao;

    @BeforeEach
    void setUp() {
        traineeDao = new TraineeDao();
        traineeDao.setTraineeStorage(new HashMap<>());
    }

    @Test
    void addStoresAndFindByIdReturnsTrainee() {
        Trainee trainee = new Trainee();
        trainee.setId(1L);

        traineeDao.add(trainee);

        assertEquals(Optional.of(trainee), traineeDao.findById(1L));
    }

    @Test
    void findByIdReturnsEmptyWhenAbsent() {
        assertTrue(traineeDao.findById(2L).isEmpty());
    }

    @Test
    void updateStoresTrainee() {
        Trainee trainee = new Trainee();
        trainee.setId(1L);

        traineeDao.update(trainee);

        assertEquals(Optional.of(trainee), traineeDao.findById(1L));
    }

    @Test
    void deleteRemovesTrainee() {
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        traineeDao.add(trainee);

        traineeDao.delete(trainee);

        assertTrue(traineeDao.findById(1L).isEmpty());
    }

    @Test
    void findAllReturnsAllTrainees() {
        Trainee t1 = new Trainee();
        t1.setId(1L);
        Trainee t2 = new Trainee();
        t2.setId(2L);
        traineeDao.add(t1);
        traineeDao.add(t2);

        assertEquals(2, traineeDao.findAll().size());
    }
}
