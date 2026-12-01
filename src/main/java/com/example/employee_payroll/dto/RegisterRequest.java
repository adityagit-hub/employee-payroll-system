package com.example.employee_payroll.dto;

import jakarta.validation.constraints.*;

import java.util.Locale;

public record RegisterRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 255)
        String email,

        @NotBlank(message = "Password is required")
        @Size(
                min = 8,
                max = 64,
                message = "Password must contain 8 to 64 characters"
        )
        String password

) {

    public RegisterRequest {

        if (name != null) {
            name = name.trim();
        }

        if (email != null) {
            email = email.trim()
                    .toLowerCase(Locale.ROOT);
        }
    }
}