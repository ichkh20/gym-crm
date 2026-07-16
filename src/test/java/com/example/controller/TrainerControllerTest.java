package com.example.controller;

import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.TrainingType;
import com.example.entity.User;
import com.example.exception.GlobalExceptionHandler;
import com.example.mapper.TrainerMapper;
import com.example.mapper.TrainingMapper;
import com.example.security.CredentialsArgumentResolver;
import com.example.service.TrainerService;
import com.example.service.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.Base64;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.entity.Training;
import java.time.LocalDate;
import java.util.List;

class TrainerControllerTest {

    @Mock
    private TrainerService trainerService;
    @Mock
    private TrainingService trainingService;

    private MockMvc mockMvc;
    private final String auth = "Basic " + Base64.getEncoder().encodeToString("Anna.Smith:pass".getBytes());

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        TrainerController controller = new TrainerController(
                trainerService, new TrainerMapper(), trainingService, new TrainingMapper());
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new CredentialsArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    private Trainer trainerWithTrainee() {
        User u = new User();
        u.setFirstName("Anna");
        u.setLastName("Smith");
        u.setUserName("Anna.Smith");
        u.setIsActive(true);
        Trainer trainer = new Trainer();
        trainer.setUser(u);
        TrainingType type = new TrainingType();
        type.setTypeName("Yoga");
        trainer.setSpecialization(type);

        Trainee trainee = new Trainee();
        User tu = new User();
        tu.setFirstName("John");
        tu.setLastName("Doe");
        tu.setUserName("John.Doe");
        trainee.setUser(tu);
        trainer.getTrainees().add(trainee);
        return trainer;
    }

    @Test
    void registerReturns201() throws Exception {
        Trainer created = trainerWithTrainee();
        created.getUser().setPassword("pass");
        when(trainerService.createTrainer(any())).thenReturn(created);

        mockMvc.perform(post("/api/trainers").contentType("application/json")
                        .content("{\"firstName\":\"Anna\",\"lastName\":\"Smith\",\"specialization\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("Anna.Smith"));
    }

    @Test
    void registerMissingSpecializationReturns400() throws Exception {
        mockMvc.perform(post("/api/trainers").contentType("application/json")
                        .content("{\"firstName\":\"Anna\",\"lastName\":\"Smith\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getProfileReturns200WithTrainees() throws Exception {
        when(trainerService.getTrainerProfile(eq("Anna.Smith"), any())).thenReturn(trainerWithTrainee());

        mockMvc.perform(get("/api/trainers/Anna.Smith").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specialization").value("Yoga"))
                .andExpect(jsonPath("$.trainees[0].username").value("John.Doe"));
    }

    @Test
    void updateProfileReturns200() throws Exception {
        when(trainerService.updateTrainer(eq("Anna.Smith"), any(), any())).thenReturn(trainerWithTrainee());

        mockMvc.perform(put("/api/trainers/Anna.Smith").header("Authorization", auth)
                        .contentType("application/json")
                        .content("{\"firstName\":\"Anna\",\"lastName\":\"Smith\",\"isActive\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Anna.Smith"));
    }

    @Test
    void getTrainingsReturns200WithTraineeName() throws Exception {
        Training t = new Training();
        t.setName("Cardio Blast");
        t.setDate(LocalDate.of(2026, 3, 1));
        t.setDuration(45L);
        TrainingType type = new TrainingType();
        type.setTypeName("Cardio");
        t.setType(type);
        User traineeUser = new User();
        traineeUser.setFirstName("John");
        traineeUser.setLastName("Doe");
        Trainee trainee = new Trainee();
        trainee.setUser(traineeUser);
        t.setTrainee(trainee);
        when(trainingService.getTrainerTrainings(eq("Anna.Smith"), any(), any(), any(), any()))
                .thenReturn(List.of(t));

        mockMvc.perform(get("/api/trainers/Anna.Smith/trainings").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trainingName").value("Cardio Blast"))
                .andExpect(jsonPath("$[0].traineeName").value("John"));
    }
}
