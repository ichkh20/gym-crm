package com.example.dao;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

@Slf4j
public abstract class AbstractHibernateDao<T> {

    private final SessionFactory sessionFactory;
    private final Class<T> entityType;

    protected AbstractHibernateDao(SessionFactory sessionFactory, Class<T> entityType) {
        this.sessionFactory = sessionFactory;
        this.entityType = entityType;
    }

    protected Session session() {
        return sessionFactory.getCurrentSession();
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
