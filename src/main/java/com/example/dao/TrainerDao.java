package com.example.dao;

import com.example.entity.Trainer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

@Repository
@Slf4j
public class TrainerDao {

    private Map<Long, Trainer> trainerStorage;

    @Autowired
    public void setTrainerStorage(Map<Long, Trainer> trainerStorage) {
        this.trainerStorage = trainerStorage;
    }

    public Trainer add(Trainer trainer) {
        log.debug("Adding trainer to storage id={}", trainer.getId());
        trainerStorage.put(trainer.getId(), trainer);
        return trainer;
    }

    public Trainer update(Trainer trainer) {
        log.debug("Updating trainer in storage id={}", trainer.getId());
        trainerStorage.put(trainer.getId(), trainer);
        return trainer;
    }

    public Optional<Trainer> findById(Long id){
        log.debug("Finding trainer in storage by id={}", id);
        return Optional.ofNullable(trainerStorage.get(id));
    }

    public Collection<Trainer> findAll(){
        log.debug("Finding all trainers in storage, count={}", trainerStorage.size());
        return new ArrayList<>(trainerStorage.values());
    }
}
