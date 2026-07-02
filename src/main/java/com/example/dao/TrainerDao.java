package com.example.dao;

import com.example.entity.Trainer;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Slf4j
public class TrainerDao extends AbstractHibernateDao<Trainer> {

    public TrainerDao(SessionFactory sessionFactory) {
        super(sessionFactory, Trainer.class);
    }

    public Optional<Trainer> findByUsername(String username) {
        log.debug("Finding trainer by username={}", username);
        return session()
                .createQuery("from Trainer t where t.user.userName = :username", Trainer.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    public boolean existsByUsername(String username) {
        Long count = session()
                .createQuery("select count(t.id) from Trainer t where t.user.userName = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
        return count > 0;
    }

    public List<Trainer> findUnassignedByTraineeUsername(String traineeUsername) {
        return session()
                .createQuery(
                        "select t from Trainer t " +
                                "where t.user.isActive = true " +
                                "and t not in (" +
                                "   select assigned from Trainee te join te.trainers assigned " +
                                "   where te.user.userName = :username)", Trainer.class)
                .setParameter("username", traineeUsername)
                .getResultList();
    }
}
