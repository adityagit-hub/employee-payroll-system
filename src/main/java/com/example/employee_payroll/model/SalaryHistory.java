
package com.example.employee_payroll.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "salary_history",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_salary_history_employee_from",
                        columnNames = {
                                "employee_id",
                                "effective_from"
                        }
                )
        }
)
public class SalaryHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Embedded
    private SalarySnapshot salarySnapshot;

    @Column(nullable = false)
    private LocalDate effectiveFrom;

    @Column(nullable = false)
    private LocalDate effectiveTo;

    @Column(nullable = false, length = 500)
    private String revisionReason;

    @Column(nullable = false, updatable = false)
    private LocalDateTime archivedAt;

    protected SalaryHistory() {
    }

    public SalaryHistory(
            SalaryStructure salary,
            LocalDate effectiveTo,
            String revisionReason) {

        this.employee = salary.getEmployee();

        this.salarySnapshot =
                SalarySnapshot.from(salary);

        this.effectiveFrom =
                salary.getEffectiveFrom();

        this.effectiveTo = effectiveTo;

        this.revisionReason = revisionReason;
    }

    @PrePersist
    protected void onCreate() {
        archivedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public SalarySnapshot getSalarySnapshot() {
        return salarySnapshot;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }

    public String getRevisionReason() {
        return revisionReason;
    }

    public LocalDateTime getArchivedAt() {
        return archivedAt;
    }
}
