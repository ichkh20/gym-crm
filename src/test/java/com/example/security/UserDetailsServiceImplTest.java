package com.example.security;

import com.example.dao.UserDao;
import com.example.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserDao userDao;
    @Mock
    private LoginAttemptService loginAttemptService;
    @InjectMocks
    private UserDetailsServiceImpl service;

    private User user(String username, String passwordHash) {
        User user = new User();
        user.setUserName(username);
        user.setPassword(passwordHash);
        return user;
    }

    @Test
    void mapsUsernamePasswordAndRole() {
        when(loginAttemptService.isBlocked("John.Doe")).thenReturn(false);
        when(userDao.findByUsername("John.Doe")).thenReturn(Optional.of(user("John.Doe", "hashed")));

        UserDetails details = service.loadUserByUsername("John.Doe");

        assertEquals("John.Doe", details.getUsername());
        assertEquals("hashed", details.getPassword());
        assertTrue(details.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_USER")));
        assertTrue(details.isAccountNonLocked());
    }

    @Test
    void marksAccountLockedWhenBlocked() {
        when(loginAttemptService.isBlocked("John.Doe")).thenReturn(true);
        when(userDao.findByUsername("John.Doe")).thenReturn(Optional.of(user("John.Doe", "hashed")));

        UserDetails details = service.loadUserByUsername("John.Doe");

        assertFalse(details.isAccountNonLocked());
    }

    @Test
    void throwsWhenUserAbsent() {
        when(userDao.findByUsername("Ghost.User")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> service.loadUserByUsername("Ghost.User"));
    }
}
