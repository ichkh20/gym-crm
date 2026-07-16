package com.example.controller;

import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import com.example.entity.TrainingType;
import com.example.entity.User;
import com.example.exception.GlobalExceptionHandler;
import com.example.mapper.TraineeMapper;
import com.example.mapper.TrainerMapper;
import com.example.mapper.TrainingMapper;
import com.example.security.CredentialsArgumentResolver;
import com.example.service.TraineeService;
import com.example.service.TrainingService;
import jakarta.persistence.EntityNotFoundException;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

class TraineeControllerTest {

    @Mock
    private TraineeService traineeService;
    @Mock
    private TrainingService trainingService;

    private MockMvc mockMvc;
    private final String auth = "Basic " + Base64.getEncoder().encodeToString("John.Doe:pass".getBytes());

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        TraineeController controller = new TraineeController(
                traineeService, new TraineeMapper(), new TrainerMapper(), trainingService, new TrainingMapper());
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new CredentialsArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    private User user(String first, String last, String username) {
        User u = new User();
        u.setFirstName(first);
        u.setLastName(last);
        u.setUserName(username);
        u.setPassword("pass");
        u.setIsActive(true);
        return u;
    }

    private Trainee traineeWithTrainer() {
        Trainee trainee = new Trainee();
        trainee.setUser(user("John", "Doe", "John.Doe"));
        Trainer trainer = new Trainer();
        trainer.setUser(user("Anna", "Smith", "Anna.Smith"));
        TrainingType type = new TrainingType();
        type.setTypeName("Cardio");
        trainer.setSpecialization(type);
        trainee.getTrainers().add(trainer);
        return trainee;
    }

    @Test
    void registerReturns201WithCredentials() throws Exception {
        Trainee created = new Trainee();
        created.setUser(user("John", "Doe", "John.Doe"));
        when(traineeService.createTrainee(any())).thenReturn(created);

        mockMvc.perform(post("/api/trainees").contentType("application/json")
                        .content("{\"firstName\":\"John\",\"lastName\":\"Doe\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("John.Doe"))
                .andExpect(jsonPath("$.password").value("pass"));
    }

    @Test
    void registerBlankFirstNameReturns400() throws Exception {
        mockMvc.perform(post("/api/trainees").contentType("application/json")
                        .content("{\"firstName\":\"\",\"lastName\":\"Doe\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getProfileReturns200WithTrainers() throws Exception {
        when(traineeService.getTraineeProfile(eq("John.Doe"), any())).thenReturn(traineeWithTrainer());

        mockMvc.perform(get("/api/trainees/John.Doe").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.trainers[0].username").value("Anna.Smith"))
                .andExpect(jsonPath("$.trainers[0].specialization").value("Cardio"));
    }

    @Test
    void getProfileNotFoundReturns404() throws Exception {
        when(traineeService.getTraineeProfile(any(), any()))
                .thenThrow(new EntityNotFoundException("Trainee not found"));

        mockMvc.perform(get("/api/trainees/Ghost.User").header("Authorization", auth))
                .andExpect(status().isNotFound());
    }

    @Test
    void activateStatusCallsActivate() throws Exception {
        mockMvc.perform(patch("/api/trainees/John.Doe/status").header("Authorization", auth)
                        .contentType("application/json").content("{\"isActive\":true}"))
                .andExpect(status().isOk());
        verify(traineeService).activateTrainee(eq("John.Doe"), any());
    }

    @Test
    void missingAuthHeaderReturns401() throws Exception {
        mockMvc.perform(get("/api/trainees/John.Doe"))
                .andExpect(status().isUnauthorized());
    }

    private Training training() {
        Training t = new Training();
        t.setName("Leg Day");
        t.setDate(LocalDate.of(2026, 3, 1));
        t.setDuration(60L);
        TrainingType type = new TrainingType();
        type.setTypeName("Cardio");
        t.setType(type);
        Trainer trainer = new Trainer();
        trainer.setUser(user("Anna", "Smith", "Anna.Smith"));
        t.setTrainer(trainer);
        Trainee trainee = new Trainee();
        trainee.setUser(user("John", "Doe", "John.Doe"));
        t.setTrainee(trainee);
        return t;
    }

    @Test
    void updateProfileReturns200WithTrainers() throws Exception {
        when(traineeService.updateTrainee(eq("John.Doe"), any(), any())).thenReturn(traineeWithTrainer());

        mockMvc.perform(put("/api/trainees/John.Doe").header("Authorization", auth)
                        .contentType("application/json")
                        .content("{\"firstName\":\"John\",\"lastName\":\"Doe\",\"isActive\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trainers[0].username").value("Anna.Smith"));
    }

    @Test
    void getUnassignedTrainersReturns200() throws Exception {
        Trainer trainer = new Trainer();
        trainer.setUser(user("Anna", "Smith", "Anna.Smith"));
        TrainingType type = new TrainingType();
        type.setTypeName("Cardio");
        trainer.setSpecialization(type);
        when(traineeService.getUnassignedTrainers(eq("John.Doe"), any())).thenReturn(List.of(trainer));

        mockMvc.perform(get("/api/trainees/John.Doe/unassigned-trainers").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("Anna.Smith"));
    }

    @Test
    void updateTrainerListReturns200() throws Exception {
        when(traineeService.updateTrainerList(eq("John.Doe"), any(), any())).thenReturn(traineeWithTrainer());

        mockMvc.perform(put("/api/trainees/John.Doe/trainers").header("Authorization", auth)
                        .contentType("application/json").content("{\"trainers\":[\"Anna.Smith\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("Anna.Smith"));
    }

    @Test
    void getTrainingsReturns200() throws Exception {
        when(trainingService.getTraineeTrainings(eq("John.Doe"), any(), any(), any(), any(), any()))
                .thenReturn(List.of(training()));

        mockMvc.perform(get("/api/trainees/John.Doe/trainings").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trainingName").value("Leg Day"))
                .andExpect(jsonPath("$[0].trainerName").value("Anna"));
    }
}
