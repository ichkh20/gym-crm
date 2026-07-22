package com.example.dao;

import com.example.entity.TrainingType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Slf4j
public class TrainingTypeDao extends AbstractHibernateDao<TrainingType> {

    public TrainingTypeDao() {
        super(TrainingType.class);
    }

    public List<TrainingType> findAll() {
        log.debug("Finding all training types");
        return session()
                .createQuery("from TrainingType", TrainingType.class)
                .getResultList();
    }
}
