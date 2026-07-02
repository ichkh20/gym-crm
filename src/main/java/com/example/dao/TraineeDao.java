package com.example.dao;

import com.example.entity.Trainee;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Slf4j
public class TraineeDao extends AbstractHibernateDao<Trainee> {

    public TraineeDao(SessionFactory sessionFactory) {
        super(sessionFactory, Trainee.class);
    }

    public Optional<Trainee> findByUsername(String username) {
        log.debug("Finding trainee by username={}", username);
        return session()
                .createQuery("from Trainee t where t.user.userName = :username", Trainee.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    public boolean existsByUsername(String username) {
        Long count = session()
                .createQuery("select count(t.id) from Trainee t where t.user.userName = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
        return count > 0;
    }
}
