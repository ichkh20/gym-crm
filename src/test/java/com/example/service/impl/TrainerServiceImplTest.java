package com.example.service.impl;

import com.example.dao.TrainerDao;
import com.example.entity.Trainer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private UserCredentialsGenerator userCredentialsGenerator;

    @InjectMocks
    private TrainerServiceImpl trainerService;

    @Test
    void createTrainerAssignsCredentials(){
        Trainer trainer = new Trainer();
        trainer.setId(1L);

        trainerService.createTrainer(trainer);

        verify(userCredentialsGenerator).assignCredentials(trainer);
        verify(trainerDao).add(trainer);
    }

    @Test
    void updateTrainerWhenMissing() {
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        when(trainerDao.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> trainerService.updateTrainer(trainer));

        verify(trainerDao, never()).update(any());
    }

    @Test
    void updateTrainerWhenPresent(){
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        when(trainerDao.findById(1L)).thenReturn(Optional.of(trainer));

        trainerService.updateTrainer(trainer);

        verify(trainerDao).update(trainer);
    }

    @Test
    void selectTrainerFromDao(){
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        when(trainerDao.findById(1L)).thenReturn(Optional.of(trainer));

        Optional<Trainer> result = trainerService.selectTrainer(1L);

        assertEquals(Optional.of(trainer), result);
    }
}
