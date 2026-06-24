package com.example.service.impl;

import com.example.dao.TrainingDao;
import com.example.entity.Training;
import com.example.service.TrainingService;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Setter(onMethod_={@Autowired})
@Service
@Slf4j
public class TrainingServiceImpl implements TrainingService {

    private TrainingDao trainingDao;

    @Override
    public Training createTraining(Training training) {
        trainingDao.add(training);
        log.info("Created training id={} name={}", training.getId(), training.getName());
        return training;
    }

    @Override
    public Optional<Training> selectTraining(Long id) {
        log.debug("Selecting training by id={}", id);
        return trainingDao.findById(id);
    }
}
