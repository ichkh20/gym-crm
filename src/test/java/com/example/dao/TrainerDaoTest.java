package com.example.dao;

import com.example.config.TestPersistenceConfig;
import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.TrainingType;
import com.example.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(TestPersistenceConfig.class)
@Transactional
class TrainerDaoTest {

    @Autowired
    private TrainerDao trainerDao;
    @Autowired
    private TraineeDao traineeDao;
    @PersistenceContext
    private EntityManager entityManager;

    private TrainingType persistType(String name) {
        TrainingType type = new TrainingType();
        type.setTypeName(name);
        entityManager.persist(type);
        return type;
    }

    private User newUser(String firstName, String lastName, String username, boolean active) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUserName(username);
        user.setPassword("pass123");
        user.setIsActive(active);
        return user;
    }

    private Trainer newTrainer(String firstName, String lastName, String username, boolean active, TrainingType type) {
        Trainer trainer = new Trainer();
        trainer.setUser(newUser(firstName, lastName, username, active));
        trainer.setSpecialization(type);
        return trainer;
    }

    @Test
    void createPersistsTrainerAndGeneratesIds() {
        Trainer saved = trainerDao.create(newTrainer("Anna", "Smith", "Anna.Smith", true, persistType("Cardio")));
        assertTrue(saved.getId() != null && saved.getUser().getId() != null);
    }

    @Test
    void findByUsernameReturnsTrainer() {
        trainerDao.create(newTrainer("Anna", "Smith", "Anna.Smith", true, persistType("Cardio")));
        assertTrue(trainerDao.findByUsername("Anna.Smith").isPresent());
    }

    @Test
    void existsByUsernameReflectsPresence() {
        trainerDao.create(newTrainer("Anna", "Smith", "Anna.Smith", true, persistType("Cardio")));
        assertTrue(trainerDao.existsByUsername("Anna.Smith"));
        assertTrue(!trainerDao.existsByUsername("Nobody.Here"));
    }

    @Test
    void existsByFirstAndLastNameReflectsPresence() {
        trainerDao.create(newTrainer("Anna", "Smith", "Anna.Smith", true, persistType("Cardio")));
        assertTrue(trainerDao.existsByFirstAndLastName("Anna", "Smith"));
        assertTrue(!trainerDao.existsByFirstAndLastName("No", "One"));
    }


    @Test
    void findUnassignedReturnsActiveTrainersNotInRoster() {
        TrainingType type = persistType("Cardio");
        Trainer assigned = trainerDao.create(newTrainer("Anna", "Smith", "Anna.Smith", true, type));
        Trainer unassignedActive = trainerDao.create(newTrainer("Bob", "Jones", "Bob.Jones", true, type));
        trainerDao.create(newTrainer("Old", "Coach", "Old.Coach", false, type));

        Trainee trainee = new Trainee();
        trainee.setUser(newUser("John", "Doe", "John.Doe", true));
        trainee.getTrainers().add(assigned);
        traineeDao.create(trainee);

        List<Trainer> unassigned = trainerDao.findUnassignedByTraineeUsername("John.Doe");

        assertEquals(1, unassigned.size());
        assertEquals("Bob.Jones", unassigned.get(0).getUser().getUserName());
    }
}
