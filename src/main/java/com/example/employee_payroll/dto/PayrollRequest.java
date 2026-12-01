
package com.example.employee_payroll.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PayrollRequest(

        @NotNull(message = "Employee ID is required")
        @Positive(message = "Employee ID must be positive")
        Long employeeId,

        @NotNull(message = "Payroll year is required")
        @Min(value = 1900, message = "Invalid payroll year")
        @Max(value = 9999, message = "Invalid payroll year")
        Integer year,

        @NotNull(message = "Payroll month is required")
        @Min(
                value = 1,
                message = "Month must be between 1 and 12"
        )
        @Max(
                value = 12,
                message = "Month must be between 1 and 12"
        )
        Integer month

) {
}
