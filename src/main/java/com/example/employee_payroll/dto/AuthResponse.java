package com.example.employee_payroll.dto;

import com.example.employee_payroll.model.Role;

public record AuthResponse(

        String token,
        String tokenType,
        Long userId,
        String name,
        String email,
        Role role

) {
}