package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.entity.Trainee;
import com.example.service.TraineeService;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Setter(onMethod_={@Autowired})
@Service
@Slf4j
public class TraineeServiceImpl implements TraineeService {

    private TraineeDao traineeDao;
    private UserCredentialsGenerator userCredentialsGenerator;

    @Override
    public Trainee createTrainee(Trainee trainee) {
        userCredentialsGenerator.assignCredentials(trainee);
        traineeDao.add(trainee);
        log.info("Created trainee id={} username={}", trainee.getId(), trainee.getUserName());
        return trainee;
    }

    @Override
    public Trainee updateTrainee(Trainee trainee) {
        if (checkIfTraineeAbsent(trainee)) {
            throw new IllegalArgumentException("No trainee found with id=" + trainee.getId());
        }
        log.info("Updated trainee id={} username={}", trainee.getId(), trainee.getUserName());
        return traineeDao.update(trainee);
    }

    @Override
    public void deleteTrainee(Trainee trainee) {
        if (checkIfTraineeAbsent(trainee)) {
            throw new IllegalArgumentException("No trainee found with id=" + trainee.getId());
        }
        log.info("Deleted trainee id={} username={}", trainee.getId(), trainee.getUserName());
        traineeDao.delete(trainee);
    }

    @Override
    public Optional<Trainee> selectTrainee(Long id) {
        log.debug("Selecting trainee by id={}", id);
        return traineeDao.findById(id);
    }

    private boolean checkIfTraineeAbsent(Trainee trainee) {
        if (traineeDao.findById(trainee.getId()).isEmpty()) {
            log.warn("No trainee found with id={}", trainee.getId());
            return true;
        }
        return false;
    }
}
