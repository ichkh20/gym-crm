package com.example.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;

@Slf4j
public abstract class AbstractHibernateDao<T> {

    @PersistenceContext
    private EntityManager entityManager;

    private final Class<T> entityType;

    protected AbstractHibernateDao(Class<T> entityType) {
        this.entityType = entityType;
    }

    protected Session session() {
        return entityManager.unwrap(Session.class);
    }

    public T create(T entity) {
        session().persist(entity);
        log.debug("Persisted {}", entityType.getSimpleName());
        return entity;
    }

    public void delete(T entity) {
        log.debug("Deleting {}", entityType.getSimpleName());
        session().remove(entity);
    }
}
