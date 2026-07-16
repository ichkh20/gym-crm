package com.example.mapper;

import com.example.dto.TrainingTypeResponse;
import com.example.entity.TrainingType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TrainingTypeMapper {

    public TrainingTypeResponse toResponse(TrainingType type) {
        return new TrainingTypeResponse(type.getId(), type.getTypeName());
    }

    public List<TrainingTypeResponse> toResponseList(List<TrainingType> types) {
        return types.stream().map(this::toResponse).toList();
    }
}
