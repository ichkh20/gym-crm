package com.example.dao;

import com.example.entity.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrainerDaoTest {

    private TrainerDao trainerDao;

    @BeforeEach
    void setUp() {
        trainerDao = new TrainerDao();
        trainerDao.setTrainerStorage(new HashMap<>());
    }

    @Test
    void addStoresAndFindByIdReturnsTrainer() {
        Trainer trainer = new Trainer();
        trainer.setId(1L);

        trainerDao.add(trainer);

        assertEquals(Optional.of(trainer), trainerDao.findById(1L));
    }

    @Test
    void findByIdReturnsEmptyWhenAbsent() {
        assertTrue(trainerDao.findById(2L).isEmpty());
    }

    @Test
    void updateStoresTrainer() {
        Trainer trainer = new Trainer();
        trainer.setId(1L);

        trainerDao.update(trainer);

        assertEquals(Optional.of(trainer), trainerDao.findById(1L));
    }

    @Test
    void findAllReturnsAllTrainers() {
        Trainer t1 = new Trainer();
        t1.setId(1L);
        Trainer t2 = new Trainer();
        t2.setId(2L);
        trainerDao.add(t1);
        trainerDao.add(t2);

        assertEquals(2, trainerDao.findAll().size());
    }
}
