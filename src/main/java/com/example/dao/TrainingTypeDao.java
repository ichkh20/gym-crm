package com.example.dao;

import com.example.entity.TrainingType;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Slf4j
public class TrainingTypeDao extends AbstractHibernateDao<TrainingType> {

    public TrainingTypeDao(SessionFactory sessionFactory) {
        super(sessionFactory, TrainingType.class);
    }

    public List<TrainingType> findAll() {
        log.debug("Finding all training types");
        return session()
                .createQuery("from TrainingType", TrainingType.class)
                .getResultList();
    }
}
