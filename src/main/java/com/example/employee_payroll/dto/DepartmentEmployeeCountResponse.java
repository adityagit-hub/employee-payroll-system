package com.example.employee_payroll.dto;

public record DepartmentEmployeeCountResponse(
        Long departmentId,
        String departmentName,
        long employeeCount
) {
}
