package com.example.service.impl;

import com.example.dao.TraineeDao;
import com.example.dao.TrainerDao;
import com.example.entity.Trainee;
import com.example.entity.Trainer;
import com.example.entity.User;
import com.example.util.PasswordGenerator;
import com.example.util.UsernameGenerator;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Setter(onMethod_={@Autowired})
@Component
@Slf4j
public class UserCredentialsGenerator {

    private TraineeDao traineeDao;
    private TrainerDao trainerDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;

    public void assignCredentials(User user) {
        Set<String> usernames = getAllUsernames();

        String userName = usernameGenerator.generate(user.getFirstName(), user.getLastName(), usernames);
        log.debug("Generated username={} for user id={}", userName , user.getId());
        String password = passwordGenerator.generate();

        user.setUserName(userName);
        user.setPassword(password);
        user.setIsActive(true);
    }


    private Set<String> getAllUsernames(){
        Set <String> usernames = new HashSet<>();
        for (Trainee t : traineeDao.findAll()){
            usernames.add(t.getUserName());
        }

        for (Trainer t : trainerDao.findAll()) {
            usernames.add(t.getUserName());
        }
        return usernames;
    }
}
