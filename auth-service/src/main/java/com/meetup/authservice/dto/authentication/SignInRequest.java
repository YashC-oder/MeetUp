package com.meetup.authservice.dto.authentication;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SignInRequest(
        @Email(message = "invalid email address")
        @NotNull(message = "email should not be empty.")
        String email,
        @Size(min = 8, message = "invalid password.")
        String password
) {}


