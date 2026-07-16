package com.example.dao;

import com.example.config.TestPersistenceConfig;
import com.example.entity.Trainee;
import com.example.entity.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(TestPersistenceConfig.class)
@Transactional
class TraineeDaoTest {

    @Autowired
    private TraineeDao traineeDao;
    @Autowired
    private SessionFactory sessionFactory;

    private Trainee newTrainee(String firstName, String lastName, String username) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUserName(username);
        user.setPassword("pass123");
        user.setIsActive(true);

        Trainee trainee = new Trainee();
        trainee.setUser(user);
        return trainee;
    }

    @Test
    void createPersistsTraineeAndGeneratesIds() {
        Trainee saved = traineeDao.create(newTrainee("John", "Doe", "John.Doe"));
        assertNotNull(saved.getId());
        assertNotNull(saved.getUser().getId());
    }

    @Test
    void findByUsernameReturnsTrainee() {
        traineeDao.create(newTrainee("Jane", "Roe", "Jane.Roe"));
        Optional<Trainee> found = traineeDao.findByUsername("Jane.Roe");
        assertTrue(found.isPresent());
        assertEquals("Jane", found.get().getUser().getFirstName());
    }

    @Test
    void findByUsernameReturnsEmptyWhenAbsent() {
        assertTrue(traineeDao.findByUsername("No.Body").isEmpty());
    }

    @Test
    void existsByUsernameReflectsPresence() {
        traineeDao.create(newTrainee("Max", "Power", "Max.Power"));
        assertTrue(traineeDao.existsByUsername("Max.Power"));
        assertFalse(traineeDao.existsByUsername("Nope.Nope"));
    }

    @Test
    void existsByFirstAndLastNameReflectsPresence() {
        traineeDao.create(newTrainee("Max", "Power", "Max.Power"));
        assertTrue(traineeDao.existsByFirstAndLastName("Max", "Power"));
        assertFalse(traineeDao.existsByFirstAndLastName("No", "Body"));
    }


    @Test
    void deleteRemovesTrainee() {
        Trainee saved = traineeDao.create(newTrainee("Del", "Ete", "Del.Ete"));
        traineeDao.delete(saved);
        assertTrue(traineeDao.findByUsername("Del.Ete").isEmpty());
    }

    @Test
    void dirtyCheckingPersistsFieldChangeWithoutExplicitUpdate() {
        traineeDao.create(newTrainee("John", "Doe", "John.Doe"));
        Session session = sessionFactory.getCurrentSession();
        session.flush();
        session.clear();

        Trainee managed = traineeDao.findByUsername("John.Doe").orElseThrow();
        managed.getUser().setPassword("changedByDirtyChecking");
        managed.setAddress("Changed Address");
        session.flush();
        session.clear();

        Trainee reloaded = traineeDao.findByUsername("John.Doe").orElseThrow();
        assertEquals("changedByDirtyChecking", reloaded.getUser().getPassword());
        assertEquals("Changed Address", reloaded.getAddress());
    }
}
