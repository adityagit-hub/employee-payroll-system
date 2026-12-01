
package com.example.employee_payroll.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SalaryStructureResponse(

        // Identification

        Long id,
        Long employeeId,
        String employeeName,
        String departmentName,

        // Earnings

        BigDecimal basicSalary,
        BigDecimal hra,
        BigDecimal transportAllowance,
        BigDecimal medicalAllowance,
        BigDecimal otherAllowances,

        // Deductions

        BigDecimal providentFund,
        BigDecimal professionalTax,
        BigDecimal incomeTax,
        BigDecimal otherDeductions,

        // Calculated values

        BigDecimal grossSalary,
        BigDecimal totalDeductions,
        BigDecimal netSalary,

        // Dates

        LocalDate effectiveFrom,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}
