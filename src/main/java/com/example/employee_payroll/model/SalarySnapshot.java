
package com.example.employee_payroll.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public class SalarySnapshot {

    // Earnings

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal basicSalary;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal hra;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal transportAllowance;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal medicalAllowance;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal otherAllowances;

    // Deductions

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal providentFund;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal professionalTax;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal incomeTax;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal otherDeductions;

    // Calculated amounts

    @Column(nullable = false, precision = 13, scale = 2)
    private BigDecimal grossSalary;

    @Column(nullable = false, precision = 13, scale = 2)
    private BigDecimal totalDeductions;

    @Column(nullable = false, precision = 13, scale = 2)
    private BigDecimal netSalary;

    protected SalarySnapshot() {
    }

    public static SalarySnapshot from(
            SalaryStructure salary) {

        SalarySnapshot snapshot = new SalarySnapshot();

        snapshot.basicSalary = salary.getBasicSalary();
        snapshot.hra = salary.getHra();

        snapshot.transportAllowance =
                salary.getTransportAllowance();

        snapshot.medicalAllowance =
                salary.getMedicalAllowance();

        snapshot.otherAllowances =
                salary.getOtherAllowances();

        snapshot.providentFund =
                salary.getProvidentFund();

        snapshot.professionalTax =
                salary.getProfessionalTax();

        snapshot.incomeTax = salary.getIncomeTax();

        snapshot.otherDeductions =
                salary.getOtherDeductions();

        snapshot.grossSalary = snapshot.basicSalary
                .add(snapshot.hra)
                .add(snapshot.transportAllowance)
                .add(snapshot.medicalAllowance)
                .add(snapshot.otherAllowances);

        snapshot.totalDeductions = snapshot.providentFund
                .add(snapshot.professionalTax)
                .add(snapshot.incomeTax)
                .add(snapshot.otherDeductions);

        snapshot.netSalary = snapshot.grossSalary
                .subtract(snapshot.totalDeductions);

        return snapshot;
    }

    public BigDecimal getBasicSalary() {
        return basicSalary;
    }

    public BigDecimal getHra() {
        return hra;
    }

    public BigDecimal getTransportAllowance() {
        return transportAllowance;
    }

    public BigDecimal getMedicalAllowance() {
        return medicalAllowance;
    }

    public BigDecimal getOtherAllowances() {
        return otherAllowances;
    }

    public BigDecimal getProvidentFund() {
        return providentFund;
    }

    public BigDecimal getProfessionalTax() {
        return professionalTax;
    }

    public BigDecimal getIncomeTax() {
        return incomeTax;
    }

    public BigDecimal getOtherDeductions() {
        return otherDeductions;
    }

    public BigDecimal getGrossSalary() {
        return grossSalary;
    }

    public BigDecimal getTotalDeductions() {
        return totalDeductions;
    }

    public BigDecimal getNetSalary() {
        return netSalary;
    }
}
