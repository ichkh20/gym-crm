package com.example.dao;

import com.example.entity.Trainer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Slf4j
public class TrainerDao extends AbstractHibernateDao<Trainer> {

    public TrainerDao() {
        super(Trainer.class);
    }

    public Optional<Trainer> findByUsername(String username) {
        log.debug("Finding trainer by username={}", username);
        return session()
                .createQuery("from Trainer t where t.user.userName = :username", Trainer.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    public Optional<Trainer> findByUsernameWithTrainees(String username) {
        log.debug("Finding trainer with trainees by username={}", username);
        return session()
                .createQuery(
                        "select distinct t from Trainer t " +
                                "join fetch t.user u " +
                                "join fetch t.specialization " +
                                "left join fetch t.trainees te " +
                                "left join fetch te.user " +
                                "where u.userName = :username", Trainer.class)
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

    public long count() {
        return session()
                .createQuery("select count(t.id) from Trainer t", Long.class)
                .getSingleResult();
    }

    public boolean existsByFirstAndLastName(String firstName, String lastName) {
        Long count = session()
                .createQuery("select count(t.id) from Trainer t " +
                        "where t.user.firstName = :firstName and t.user.lastName = :lastName", Long.class)
                .setParameter("firstName", firstName)
                .setParameter("lastName", lastName)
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
