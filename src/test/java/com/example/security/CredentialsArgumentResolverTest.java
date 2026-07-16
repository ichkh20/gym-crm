package com.example.security;

import com.example.exception.AuthenticationException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.context.request.NativeWebRequest;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CredentialsArgumentResolverTest {

    @Mock
    private NativeWebRequest webRequest;
    @Mock
    private HttpServletRequest request;

    private final CredentialsArgumentResolver resolver = new CredentialsArgumentResolver();

    @Test
    void decodesBasicAuthHeader() {
        when(webRequest.getNativeRequest(HttpServletRequest.class)).thenReturn(request);
        String header = "Basic " + Base64.getEncoder().encodeToString("John.Doe:secret".getBytes());
        when(request.getHeader("Authorization")).thenReturn(header);

        Credentials credentials = (Credentials) resolver.resolveArgument(null, null, webRequest, null);

        assertEquals("John.Doe", credentials.username());
        assertEquals("secret", credentials.password());
    }

    @Test
    void throwsWhenHeaderMissing() {
        when(webRequest.getNativeRequest(HttpServletRequest.class)).thenReturn(request);
        when(request.getHeader("Authorization")).thenReturn(null);

        assertThrows(AuthenticationException.class,
                () -> resolver.resolveArgument(null, null, webRequest, null));
    }
}
