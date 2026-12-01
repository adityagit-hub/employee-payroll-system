
package com.example.employee_payroll.repository;

import com.example.employee_payroll.model.Payroll;
import com.example.employee_payroll.model.PayrollStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface PayrollRepository
        extends JpaRepository<Payroll, Long> {

    // Duplicate payroll check

    boolean existsByEmployee_IdAndPayrollMonth(
            Long employeeId,
            LocalDate payrollMonth
    );

    // Retrieve specific employee payroll

    Optional<Payroll> findByEmployee_IdAndPayrollMonth(
            Long employeeId,
            LocalDate payrollMonth
    );

    // Retrieve employee payroll history

    Page<Payroll> findAllByEmployee_IdOrderByPayrollMonthDesc(
            Long employeeId,
            Pageable pageable
    );

    // Retrieve all payrolls for a month

    Page<Payroll> findAllByPayrollMonth(
            LocalDate payrollMonth,
            Pageable pageable
    );

    // Retrieve payrolls by status

    Page<Payroll> findAllByStatus(
            PayrollStatus status,
            Pageable pageable
    );

    // Filter payrolls by month and status

    Page<Payroll> findAllByPayrollMonthAndStatus(
            LocalDate payrollMonth,
            PayrollStatus status,
            Pageable pageable
    );

    // Count payroll records for a month

    long countByPayrollMonth(
            LocalDate payrollMonth
    );

    // Count payroll records by month and status

    long countByPayrollMonthAndStatus(
            LocalDate payrollMonth,
            PayrollStatus status
    );
}
