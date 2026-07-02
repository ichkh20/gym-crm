package com.example.dao;

import com.example.config.TestPersistenceConfig;
import com.example.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(TestPersistenceConfig.class)
@Transactional
class UserDaoTest {

    @Autowired
    private UserDao userDao;

    private User newUser(String firstName, String lastName, String username) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUserName(username);
        user.setPassword("pass123");
        user.setIsActive(true);
        return user;
    }

    @Test
    void findByUsernameReturnsUser() {
        userDao.create(newUser("John", "Doe", "John.Doe"));
        assertTrue(userDao.findByUsername("John.Doe").isPresent());
        assertEquals("Doe", userDao.findByUsername("John.Doe").get().getLastName());
    }

    @Test
    void findByUsernameReturnsEmptyWhenAbsent() {
        assertTrue(userDao.findByUsername("Ghost.User").isEmpty());
    }
}
