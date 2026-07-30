package com.example.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BruteForceListenerTest {

    @Mock
    private LoginAttemptService loginAttemptService;
    @InjectMocks
    private BruteForceListener listener;

    private Authentication authentication(String username) {
        return new UsernamePasswordAuthenticationToken(username, "pass");
    }

    @Test
    void failedLoginRecordsFailure() {
        AuthenticationFailureBadCredentialsEvent event = new AuthenticationFailureBadCredentialsEvent(
                authentication("John.Doe"), new BadCredentialsException("bad"));

        listener.onFailure(event);

        verify(loginAttemptService).loginFailed("John.Doe");
    }

    @Test
    void successfulLoginResetsAttempts() {
        AuthenticationSuccessEvent event = new AuthenticationSuccessEvent(authentication("John.Doe"));

        listener.onSuccess(event);

        verify(loginAttemptService).loginSucceeded("John.Doe");
    }
}
