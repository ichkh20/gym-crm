package com.example.config;

import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.Training;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Component
@Slf4j
public class StorageInitializer implements BeanPostProcessor {

    private final String dataFilePath;
    private StorageData data;

    public StorageInitializer(@Value("${storage.init.file}") String dataFilePath) {
        this.dataFilePath = dataFilePath;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        switch (beanName) {
            case "traineeStorage" -> index((Map<Long, Trainee>) bean, load().getTrainees(), Trainee::getId);
            case "trainerStorage" -> index((Map<Long, Trainer>) bean, load().getTrainers(), Trainer::getId);
            case "trainingStorage" -> index((Map<Long, Training>) bean, load().getTrainings(), Training::getId);
            default -> { }
        }
        return bean;
    }

    private synchronized StorageData load() {
        if (data == null) {
            log.debug("Loading storage data from {}", dataFilePath);
            ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
            try (InputStream in = new ClassPathResource(dataFilePath).getInputStream()) {
                data = mapper.readValue(in, StorageData.class);
            } catch (IOException e) {
                log.error("Failed to load storage file: {}", dataFilePath, e);
                throw new IllegalStateException("Failed to load storage file: " + dataFilePath, e);
            }
            log.info("Loaded data: {} trainees, {} trainers, {} trainings",
                    size(data.getTrainees()), size(data.getTrainers()), size(data.getTrainings()));
        }
        return data;
    }

    private <T> void index(Map<Long, T> target, List<T> items, Function<T, Long> idExtractor) {
        if (items != null) {
            items.forEach(item -> target.put(idExtractor.apply(item), item));
        }
    }

    private int size(List<?> list) {
        return list == null ? 0 : list.size();
    }
}
