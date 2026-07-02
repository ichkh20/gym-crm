package com.example.util;

import com.example.entity.User;
import org.springframework.util.Assert;

public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static void validateUser(User user) {
        Assert.notNull(user, "User must not be null");
        Assert.hasText(user.getFirstName(), "First name is required");
        Assert.hasText(user.getLastName(), "Last name is required");
    }
}
