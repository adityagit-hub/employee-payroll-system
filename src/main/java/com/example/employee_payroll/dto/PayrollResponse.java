
package com.example.employee_payroll.dto;

import com.example.employee_payroll.model.PayrollStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record PayrollResponse(

        Long id,
        Long employeeId,

        String employeeName,
        String departmentName,

        LocalDate payrollMonth,

        SalarySnapshotResponse salary,

        PayrollStatus status,

        LocalDateTime generatedAt,
        LocalDateTime approvedAt,
        LocalDateTime paidAt

) {
}
