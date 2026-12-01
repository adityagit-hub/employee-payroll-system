
package com.example.employee_payroll.dto;

import com.example.employee_payroll.model.PayrollStatus;

import jakarta.validation.constraints.NotNull;

public record PayrollStatusUpdateRequest(

        @NotNull(message = "Payroll status is required")
        PayrollStatus status

) {
}
