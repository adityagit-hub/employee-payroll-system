
package com.example.employee_payroll.dto;

import com.example.employee_payroll.model.SalarySnapshot;

import java.math.BigDecimal;

public record SalarySnapshotResponse(

        BigDecimal basicSalary,
        BigDecimal hra,
        BigDecimal transportAllowance,
        BigDecimal medicalAllowance,
        BigDecimal otherAllowances,

        BigDecimal providentFund,
        BigDecimal professionalTax,
        BigDecimal incomeTax,
        BigDecimal otherDeductions,

        BigDecimal grossSalary,
        BigDecimal totalDeductions,
        BigDecimal netSalary

) {

    public static SalarySnapshotResponse from(
            SalarySnapshot snapshot) {

        return new SalarySnapshotResponse(

                snapshot.getBasicSalary(),
                snapshot.getHra(),
                snapshot.getTransportAllowance(),
                snapshot.getMedicalAllowance(),
                snapshot.getOtherAllowances(),

                snapshot.getProvidentFund(),
                snapshot.getProfessionalTax(),
                snapshot.getIncomeTax(),
                snapshot.getOtherDeductions(),

                snapshot.getGrossSalary(),
                snapshot.getTotalDeductions(),
                snapshot.getNetSalary()
        );
    }
}
