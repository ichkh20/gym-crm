package com.example.dao;

import com.example.entity.Training;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

@Repository
@Slf4j
public class TrainingDao {

    private Map<Long, Training> trainingStorage;

    @Autowired
    public void setTrainingStorage(Map<Long, Training> trainingStorage) {
        this.trainingStorage = trainingStorage;
    }

    public Training add(Training training) {
        log.debug("Adding training to storage id={}", training.getId());
        trainingStorage.put(training.getId(), training);
        return training;
    }

    public Optional<Training> findById(Long id) {
        log.debug("Finding training in storage by id={}", id);
        return Optional.ofNullable(trainingStorage.get(id));
    }

    public Collection<Training> findAll(){
        log.debug("Finding all trainings in storage, count={}", trainingStorage.size());
        return new ArrayList<>(trainingStorage.values());
    }
}
