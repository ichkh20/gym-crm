package com.example.mapper;

import com.example.dto.RegistrationResponse;
import com.example.service.RegistrationResult;
import com.example.dto.TraineeProfileResponse;
import com.example.dto.TraineeRegistrationRequest;
import com.example.dto.TrainerSummary;
import com.example.dto.UpdateTraineeProfileRequest;
import com.example.entity.Trainee;
import com.example.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TraineeMapper {

    public Trainee toEntity(TraineeRegistrationRequest request) {
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        Trainee trainee = new Trainee();
        trainee.setUser(user);
        trainee.setDateOfBirth(request.getDateOfBirth());
        trainee.setAddress(request.getAddress());
        return trainee;
    }

    public Trainee toEntity(UpdateTraineeProfileRequest request) {
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setIsActive(request.getIsActive());

        Trainee trainee = new Trainee();
        trainee.setUser(user);
        trainee.setDateOfBirth(request.getDateOfBirth());
        trainee.setAddress(request.getAddress());
        return trainee;
    }

    public RegistrationResponse toRegistrationResponse(RegistrationResult<Trainee> result, String token) {
        return new RegistrationResponse(
                result.entity().getUser().getUserName(),
                result.rawPassword(),
                token);
    }

    public TraineeProfileResponse toProfileResponse(Trainee trainee) {
        List<TrainerSummary> trainers = trainee.getTrainers().stream()
                .map(trainer -> new TrainerSummary(
                        trainer.getUser().getUserName(),
                        trainer.getUser().getFirstName(),
                        trainer.getUser().getLastName(),
                        trainer.getSpecialization().getTypeName()))
                .toList();

        return TraineeProfileResponse.builder()
                .username(trainee.getUser().getUserName())
                .firstName(trainee.getUser().getFirstName())
                .lastName(trainee.getUser().getLastName())
                .dateOfBirth(trainee.getDateOfBirth())
                .address(trainee.getAddress())
                .isActive(trainee.getUser().getIsActive())
                .trainers(trainers)
                .build();
    }
}
