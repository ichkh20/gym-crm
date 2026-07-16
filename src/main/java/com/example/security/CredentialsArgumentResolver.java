package com.example.security;

import com.example.exception.AuthenticationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class CredentialsArgumentResolver implements HandlerMethodArgumentResolver {

    private static final String BASIC_PREFIX = "Basic ";

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return Credentials.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        String header = request != null ? request.getHeader("Authorization") : null;

        if (header == null || !header.startsWith(BASIC_PREFIX)) {
            throw new AuthenticationException("Missing or invalid Authorization header");
        }

        String decoded = new String(
                Base64.getDecoder().decode(header.substring(BASIC_PREFIX.length())),
                StandardCharsets.UTF_8);

        int separator = decoded.indexOf(':');
        if (separator < 0) {
            throw new AuthenticationException("Malformed Basic credentials");
        }

        return new Credentials(decoded.substring(0, separator), decoded.substring(separator + 1));
    }
}
