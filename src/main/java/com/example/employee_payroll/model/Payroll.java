
package com.example.employee_payroll.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "payrolls",
        uniqueConstraints = {

                @UniqueConstraint(
                        name = "uk_payroll_employee_month",
                        columnNames = {
                                "employee_id",
                                "payroll_month"
                        }
                )
        }
)
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "employee_id",
            nullable = false
    )
    private Employee employee;

    @Column(nullable = false, length = 255)
    private String employeeName;

    @Column(nullable = false, length = 100)
    private String departmentName;

    @Column(nullable = false)
    private LocalDate payrollMonth;

    @Embedded
    private SalarySnapshot salarySnapshot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PayrollStatus status =
            PayrollStatus.GENERATED;

    @Column(nullable = false, updatable = false)
    private LocalDateTime generatedAt;

    private LocalDateTime approvedAt;

    private LocalDateTime paidAt;

    // Constructors

    protected Payroll() {
    }

    public Payroll(
            Employee employee,
            LocalDate payrollMonth,
            SalarySnapshot salarySnapshot) {

        if (payrollMonth == null ||
                payrollMonth.getDayOfMonth() != 1) {

            throw new IllegalArgumentException(
                    "Payroll month must be represented by its first day"
            );
        }

        if (salarySnapshot == null) {
            throw new IllegalArgumentException(
                    "Salary snapshot is required"
            );
        }

        this.employee = employee;

        this.employeeName =
                employee.getFirstName()
                        + " "
                        + employee.getLastName();

        this.departmentName =
                employee.getDepartment().getName();

        this.payrollMonth = payrollMonth;

        this.salarySnapshot = salarySnapshot;

        this.status = PayrollStatus.GENERATED;
    }

    @PrePersist
    protected void onCreate() {

        generatedAt = LocalDateTime.now();
    }

    // Getters

    public Long getId() {
        return id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public LocalDate getPayrollMonth() {
        return payrollMonth;
    }

    public SalarySnapshot getSalarySnapshot() {
        return salarySnapshot;
    }

    public PayrollStatus getStatus() {
        return status;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    // Status-related setters

    public void setStatus(PayrollStatus status) {
        this.status = status;
    }

    public void setApprovedAt(
            LocalDateTime approvedAt) {

        this.approvedAt = approvedAt;
    }

    public void setPaidAt(
            LocalDateTime paidAt) {

        this.paidAt = paidAt;
    }
}
