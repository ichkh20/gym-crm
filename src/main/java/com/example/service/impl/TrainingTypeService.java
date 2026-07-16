package com.example.service.impl;

import com.example.dao.TrainingTypeDao;
import com.example.entity.TrainingType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class TrainingTypeService {

    private final TrainingTypeDao trainingTypeDao;

    @Transactional(readOnly = true)
    public List<TrainingType> getAll() {
        log.debug("Selecting all training types");
        return trainingTypeDao.findAll();
    }
}
