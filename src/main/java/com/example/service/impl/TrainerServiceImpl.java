package com.example.service.impl;

import com.example.dao.TrainerDao;
import com.example.entity.Trainer;
import com.example.service.TrainerService;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Setter(onMethod_={@Autowired})
@Service
@Slf4j
public class TrainerServiceImpl implements TrainerService {

    private TrainerDao trainerDao;
    private UserCredentialsGenerator userCredentialsGenerator;


    @Override
    public Trainer createTrainer(Trainer trainer) {
        userCredentialsGenerator.assignCredentials(trainer);
        trainerDao.add(trainer);
        log.info("Created trainer id={} username={}", trainer.getId(), trainer.getUserName());
        return trainer;
    }

    @Override
    public Trainer updateTrainer(Trainer trainer) {
        if (checkIfTrainerAbsent(trainer)) {
            throw new IllegalArgumentException("No trainer found with id=" + trainer.getId());
        }
        log.info("Updated trainer id={} username={}", trainer.getId(), trainer.getUserName());
        return trainerDao.update(trainer);
    }

    @Override
    public Optional<Trainer> selectTrainer(Long id) {
        log.debug("Selecting trainer by id={}", id);
        return trainerDao.findById(id);
    }

    private boolean checkIfTrainerAbsent(Trainer trainer) {
        if (trainerDao.findById(trainer.getId()).isEmpty()) {
            log.warn("No trainer found with id={}", trainer.getId());
            return true;
        }
        return false;
    }
}
