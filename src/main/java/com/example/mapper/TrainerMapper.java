package com.example.mapper;

import com.example.dto.RegistrationResponse;
import com.example.service.RegistrationResult;
import com.example.dto.TraineeSummary;
import com.example.dto.TrainerProfileResponse;
import com.example.dto.TrainerRegistrationRequest;
import com.example.dto.TrainerSummary;
import com.example.dto.UpdateTrainerProfileRequest;
import com.example.entity.Trainer;
import com.example.entity.TrainingType;
import com.example.entity.User;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
public class TrainerMapper {
    public Trainer toEntity(TrainerRegistrationRequest request) {
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        TrainingType specialization = new TrainingType();
        specialization.setId(request.getSpecialization());

        Trainer trainer = new Trainer();
        trainer.setUser(user);
        trainer.setSpecialization(specialization);
        return trainer;
    }

    public RegistrationResponse toRegistrationResponse(RegistrationResult<Trainer> result, String token) {
        return new RegistrationResponse(
                result.entity().getUser().getUserName(),
                result.rawPassword(),
                token);
    }

    public TrainerSummary toSummary(Trainer trainer) {
        return new TrainerSummary(
                trainer.getUser().getUserName(),
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                trainer.getSpecialization().getTypeName()
        );
    }

    public List<TrainerSummary> toSummaryList(Collection<Trainer> trainers) {
        return trainers.stream().map(this::toSummary).toList();
    }

    public Trainer toEntity(UpdateTrainerProfileRequest request) {
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setIsActive(request.getIsActive());

        Trainer trainer = new Trainer();
        trainer.setUser(user);
        return trainer;
    }

    public TrainerProfileResponse toProfileResponse(Trainer trainer) {
        List<TraineeSummary> trainees = trainer.getTrainees().stream()
                .map(trainee -> new TraineeSummary(
                        trainee.getUser().getUserName(),
                        trainee.getUser().getFirstName(),
                        trainee.getUser().getLastName()))
                .toList();

        return TrainerProfileResponse.builder()
                .username(trainer.getUser().getUserName())
                .firstName(trainer.getUser().getFirstName())
                .lastName(trainer.getUser().getLastName())
                .specialization(trainer.getSpecialization().getTypeName())
                .isActive(trainer.getUser().getIsActive())
                .trainees(trainees)
                .build();
    }
}
