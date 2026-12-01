
package com.example.employee_payroll.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SalaryHistoryResponse(

        Long id,
        Long employeeId,

        SalarySnapshotResponse salary,

        LocalDate effectiveFrom,
        LocalDate effectiveTo,

        String revisionReason,

        LocalDateTime archivedAt

) {
}
