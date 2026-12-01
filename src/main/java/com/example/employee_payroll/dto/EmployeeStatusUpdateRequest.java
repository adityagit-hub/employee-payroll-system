
package com.example.employee_payroll.dto;

import com.example.employee_payroll.model.EmployeeStatus;
import jakarta.validation.constraints.NotNull;

public record EmployeeStatusUpdateRequest(

        @NotNull(message = "Employee status is required")
        EmployeeStatus employmentStatus

) {}
