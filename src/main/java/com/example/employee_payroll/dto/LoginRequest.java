package com.example.employee_payroll.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.Locale;

public record LoginRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        String email,

        @NotBlank(message = "Password is required")
        String password

) {

    public LoginRequest {

        if (email != null) {
            email = email.trim()
                    .toLowerCase(Locale.ROOT);
        }
    }
}