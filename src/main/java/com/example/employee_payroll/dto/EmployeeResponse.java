package com.example.employee_payroll.dto;

import com.example.employee_payroll.model.EmployeeStatus;

import java.time.LocalDate;
//EmployeeResponse
//
//
//Sends information to the client

public record EmployeeResponse(

        Long id,

        String firstName,
        String lastName,
        String email,
        String phone,

        Long departmentId,
        String departmentName,

        String jobTitle,
        LocalDate joiningDate,
        EmployeeStatus employmentStatus

) {
}