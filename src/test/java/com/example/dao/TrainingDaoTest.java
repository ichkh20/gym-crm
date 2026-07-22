package com.example.dao;

import com.example.config.TestPersistenceConfig;
import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import com.example.entity.TrainingType;
import com.example.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringJUnitConfig(TestPersistenceConfig.class)
@Transactional
class TrainingDaoTest {

    @Autowired
    private TrainingDao trainingDao;
    @Autowired
    private TraineeDao traineeDao;
    @Autowired
    private TrainerDao trainerDao;
    @PersistenceContext
    private EntityManager entityManager;

    private Trainee trainee;
    private Trainer trainer;
    private TrainingType type;

    @BeforeEach
    void setUp() {
        type = new TrainingType();
        type.setTypeName("Cardio");
        entityManager.persist(type);

        trainee = new Trainee();
        trainee.setUser(newUser("John", "Doe", "John.Doe"));
        traineeDao.create(trainee);

        trainer = new Trainer();
        trainer.setUser(newUser("Anna", "Smith", "Anna.Smith"));
        trainer.setSpecialization(type);
        trainerDao.create(trainer);

        addTraining("Jan Session", LocalDate.of(2026, 1, 10));
        addTraining("Feb Session", LocalDate.of(2026, 2, 10));
    }

    private User newUser(String firstName, String lastName, String username) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUserName(username);
        user.setPassword("pass123");
        user.setIsActive(true);
        return user;
    }

    private void addTraining(String name, LocalDate date) {
        Training training = new Training();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setType(type);
        training.setName(name);
        training.setDate(date);
        training.setDuration(60L);
        trainingDao.create(training);
    }

    @Test
    void traineeTrainingsNoFiltersReturnsAll() {
        assertEquals(2, trainingDao.findTraineeTrainings("John.Doe", null, null, null, null).size());
    }

    @Test
    void traineeTrainingsFilteredByFromDate() {
        List<Training> result = trainingDao.findTraineeTrainings(
                "John.Doe", LocalDate.of(2026, 2, 1), null, null, null);
        assertEquals(1, result.size());
        assertEquals("Feb Session", result.get(0).getName());
    }

    @Test
    void traineeTrainingsFilteredByTrainerFirstName() {
        assertEquals(2, trainingDao.findTraineeTrainings("John.Doe", null, null, "Anna", null).size());
        assertEquals(0, trainingDao.findTraineeTrainings("John.Doe", null, null, "Nobody", null).size());
    }

    @Test
    void traineeTrainingsFilteredByType() {
        assertEquals(2, trainingDao.findTraineeTrainings("John.Doe", null, null, null, "Cardio").size());
        assertEquals(0, trainingDao.findTraineeTrainings("John.Doe", null, null, null, "Yoga").size());
    }

    @Test
    void trainerTrainingsFilteredByTraineeFirstName() {
        assertEquals(2, trainingDao.findTrainerTrainings("Anna.Smith", null, null, "John").size());
        assertEquals(0, trainingDao.findTrainerTrainings("Anna.Smith", null, null, "Ghost").size());
    }

    @Test
    void trainerTrainingsFilteredByToDate() {
        List<Training> result = trainingDao.findTrainerTrainings(
                "Anna.Smith", null, LocalDate.of(2026, 1, 31), null);
        assertEquals(1, result.size());
        assertEquals("Jan Session", result.get(0).getName());
    }
}
