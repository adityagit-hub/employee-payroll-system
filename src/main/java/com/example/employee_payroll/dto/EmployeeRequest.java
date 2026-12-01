
package com.example.employee_payroll.dto;

import com.example.employee_payroll.model.EmployeeStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.Locale;

// Receives information from the client
public record EmployeeRequest(

        @NotBlank(message = "First name is required")
        String firstName,

        @NotBlank(message = "Last name is required")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        String email,

        @Pattern(
                regexp = "^[0-9]{10}$",
                message = "Phone number must contain exactly 10 digits"
        )
        String phone,

        @NotNull(message = "Department ID is required")
        @Positive(message = "Department ID must be positive")
        Long departmentId,

        @NotBlank(message = "Job title is required")
        String jobTitle,

        @NotNull(message = "Joining date is required")
        @PastOrPresent(message = "Joining date cannot be in the future")
        LocalDate joiningDate,

        @NotNull(message = "Employment status is required")
        EmployeeStatus employmentStatus

) {

    // Compact constructor: normalizes email before validation
    public EmployeeRequest {
        if (email != null) {
            email = email.trim().toLowerCase(Locale.ROOT);
        }
    }
}
