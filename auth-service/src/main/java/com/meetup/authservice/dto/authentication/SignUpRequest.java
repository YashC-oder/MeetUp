package com.meetup.authservice.dto.authentication;

import jakarta.validation.constraints.*;

public record SignUpRequest(
        @NotBlank(message = "name should not be empty.")
        String name,

        @Email(message = "please enter valid email address.")
        @NotNull(message = "email should not be empty.")
        String email,

        @Size(min = 8, message = "password must be at least 8 characters long.")
        String password
) {}


