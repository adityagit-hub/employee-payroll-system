
package com.example.employee_payroll.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SalaryRevisionRequest(

        @NotNull(message = "Salary details are required")
        @Valid
        SalaryStructureRequest salary,

        @NotBlank(message = "Revision reason is required")
        @Size(
                max = 500,
                message = "Revision reason cannot exceed 500 characters"
        )
        String revisionReason

) {

    public SalaryRevisionRequest {

        if (revisionReason != null) {
            revisionReason = revisionReason.trim();
        }
    }
}
