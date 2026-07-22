package com.example.dao;

import com.example.config.TestPersistenceConfig;
import com.example.entity.TrainingType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringJUnitConfig(TestPersistenceConfig.class)
@Transactional
class TrainingTypeDaoTest {

    @Autowired
    private TrainingTypeDao trainingTypeDao;
    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void findAllReturnsPersistedTypes() {
        TrainingType type = new TrainingType();
        type.setTypeName("Cardio");
        entityManager.persist(type);

        assertFalse(trainingTypeDao.findAll().isEmpty());
    }
}
