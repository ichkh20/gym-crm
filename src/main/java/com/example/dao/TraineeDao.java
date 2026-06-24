package com.example.dao;

import com.example.entity.Trainee;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

@Repository
@Slf4j
public class TraineeDao {

    private Map<Long, Trainee> traineeStorage;

    @Autowired
    public void setTraineeStorage(Map<Long, Trainee> traineeStorage) {
        this.traineeStorage = traineeStorage;
    }

    public Trainee add(Trainee trainee) {
        log.debug("Adding trainee to storage id={}", trainee.getId());
        traineeStorage.put(trainee.getId(), trainee);
        return trainee;
    }

    public Trainee update(Trainee trainee) {
        log.debug("Updating trainee in storage id={}", trainee.getId());
        traineeStorage.put(trainee.getId(), trainee);
        return trainee;
    }

    public void delete(Trainee trainee) {
        log.debug("Deleting trainee from storage id={}", trainee.getId());
        traineeStorage.remove(trainee.getId());
    }

    public Optional<Trainee> findById(Long id){
        log.debug("Finding trainee in storage by id={}", id);
        return Optional.ofNullable(traineeStorage.get(id));
    }

    public Collection<Trainee> findAll(){
        log.debug("Finding all trainees in storage, count={}", traineeStorage.size());
        return new ArrayList<>(traineeStorage.values());
    }

}
