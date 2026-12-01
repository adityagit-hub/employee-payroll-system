
package com.example.employee_payroll.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalaryStructureRequest(

        @NotNull(message = "Employee ID is required")
        @Positive(message = "Employee ID must be positive")
        Long employeeId,

        // Earnings

        @NotNull(message = "Basic salary is required")
        @DecimalMin(
                value = "0.01",
                message = "Basic salary must be at least 0.01"
        )
        @Digits(
                integer = 10,
                fraction = 2,
                message = "Invalid basic salary precision"
        )
        BigDecimal basicSalary,

        @PositiveOrZero(message = "HRA cannot be negative")
        @Digits(integer = 10, fraction = 2)
        BigDecimal hra,

        @PositiveOrZero(
                message = "Transport allowance cannot be negative"
        )
        @Digits(integer = 10, fraction = 2)
        BigDecimal transportAllowance,

        @PositiveOrZero(
                message = "Medical allowance cannot be negative"
        )
        @Digits(integer = 10, fraction = 2)
        BigDecimal medicalAllowance,

        @PositiveOrZero(
                message = "Other allowances cannot be negative"
        )
        @Digits(integer = 10, fraction = 2)
        BigDecimal otherAllowances,

        // Deductions

        @PositiveOrZero(
                message = "Provident fund cannot be negative"
        )
        @Digits(integer = 10, fraction = 2)
        BigDecimal providentFund,

        @PositiveOrZero(
                message = "Professional tax cannot be negative"
        )
        @Digits(integer = 10, fraction = 2)
        BigDecimal professionalTax,

        @PositiveOrZero(
                message = "Income tax cannot be negative"
        )
        @Digits(integer = 10, fraction = 2)
        BigDecimal incomeTax,

        @PositiveOrZero(
                message = "Other deductions cannot be negative"
        )
        @Digits(integer = 10, fraction = 2)
        BigDecimal otherDeductions,

        @NotNull(message = "Effective date is required")
        LocalDate effectiveFrom

) {

    // Compact constructor

    public SalaryStructureRequest {

        hra = defaultToZero(hra);

        transportAllowance =
                defaultToZero(transportAllowance);

        medicalAllowance =
                defaultToZero(medicalAllowance);

        otherAllowances =
                defaultToZero(otherAllowances);

        providentFund =
                defaultToZero(providentFund);

        professionalTax =
                defaultToZero(professionalTax);

        incomeTax =
                defaultToZero(incomeTax);

        otherDeductions =
                defaultToZero(otherDeductions);
    }

    private static BigDecimal defaultToZero(
            BigDecimal value) {

        return value == null
                ? BigDecimal.ZERO
                : value;
    }
}
