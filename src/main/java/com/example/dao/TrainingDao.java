package com.example.dao;

import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import com.example.entity.TrainingType;
import com.example.entity.User;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
@Slf4j
public class TrainingDao extends AbstractHibernateDao<Training> {

    public TrainingDao(SessionFactory sessionFactory) {
        super(sessionFactory, Training.class);
    }

    public List<Training> findTraineeTrainings(String traineeUsername, LocalDate fromDate, LocalDate toDate,
                                               String trainerFirstName, String trainingTypeName) {
        Session session = session();
        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Training> cq = cb.createQuery(Training.class);
        Root<Training> training = cq.from(Training.class);

        Join<Training, Trainee> trainee = training.join("trainee");
        Join<Trainee, User> traineeUser = trainee.join("user");

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(traineeUser.get("userName"), traineeUsername));
        addDateRange(cb, training, predicates, fromDate, toDate);

        if (trainerFirstName != null) {
            Join<Training, Trainer> trainer = training.join("trainer");
            Join<Trainer, User> trainerUser = trainer.join("user");
            predicates.add(cb.equal(trainerUser.get("firstName"), trainerFirstName));
        }
        if (trainingTypeName != null) {
            Join<Training, TrainingType> type = training.join("type");
            predicates.add(cb.equal(type.get("typeName"), trainingTypeName));
        }

        log.debug("Querying trainee trainings for username={}", traineeUsername);
        return execute(session, cq, training, predicates);
    }

    public List<Training> findTrainerTrainings(String trainerUsername, LocalDate fromDate, LocalDate toDate,
                                               String traineeFirstName) {
        Session session = session();
        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Training> cq = cb.createQuery(Training.class);
        Root<Training> training = cq.from(Training.class);

        Join<Training, Trainer> trainer = training.join("trainer");
        Join<Trainer, User> trainerUser = trainer.join("user");

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(trainerUser.get("userName"), trainerUsername));
        addDateRange(cb, training, predicates, fromDate, toDate);

        if (traineeFirstName != null) {
            Join<Training, Trainee> trainee = training.join("trainee");
            Join<Trainee, User> traineeUser = trainee.join("user");
            predicates.add(cb.equal(traineeUser.get("firstName"), traineeFirstName));
        }

        log.debug("Querying trainer trainings for username={}", trainerUsername);
        return execute(session, cq, training, predicates);
    }

    private void addDateRange(CriteriaBuilder cb, Root<Training> training, List<Predicate> predicates,
                              LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null) {
            predicates.add(cb.greaterThanOrEqualTo(training.<LocalDate>get("date"), fromDate));
        }
        if (toDate != null) {
            predicates.add(cb.lessThanOrEqualTo(training.<LocalDate>get("date"), toDate));
        }
    }

    private List<Training> execute(Session session, CriteriaQuery<Training> cq,
                                   Root<Training> training, List<Predicate> predicates) {
        cq.select(training).where(predicates.toArray(new Predicate[0]));
        return session.createQuery(cq).getResultList();
    }
}
