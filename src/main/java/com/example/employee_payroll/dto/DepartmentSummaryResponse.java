
package com.example.employee_payroll.dto;

public record DepartmentSummaryResponse(
        Long id,
        String name,
        String description,
        boolean active,
        long employeeCount
) {
}
