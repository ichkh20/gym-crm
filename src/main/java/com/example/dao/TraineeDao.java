package com.example.dao;

import com.example.entity.Trainee;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Slf4j
public class TraineeDao extends AbstractHibernateDao<Trainee> {

    public TraineeDao() {
        super(Trainee.class);
    }

    public Optional<Trainee> findByUsername(String username) {
        log.debug("Finding trainee by username={}", username);
        return session()
                .createQuery("from Trainee t where t.user.userName = :username", Trainee.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    public Optional<Trainee> findByUsernameWithTrainers(String username) {
        log.debug("Finding trainee with trainers by username={}", username);
        return session()
                .createQuery(
                        "select distinct t from Trainee t " +
                                "join fetch t.user u " +
                                "left join fetch t.trainers tr " +
                                "left join fetch tr.user " +
                                "left join fetch tr.specialization " +
                                "where u.userName = :username", Trainee.class)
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

    public long count() {
        return session()
                .createQuery("select count(t.id) from Trainee t", Long.class)
                .getSingleResult();
    }

    public boolean existsByFirstAndLastName(String firstName, String lastName) {
        Long count = session()
                .createQuery("select count(t.id) from Trainee t " +
                        "where t.user.firstName = :firstName and t.user.lastName = :lastName", Long.class)
                .setParameter("firstName", firstName)
                .setParameter("lastName", lastName)
                .getSingleResult();
        return count > 0;
    }
}
