
package com.example.employee_payroll.repository;

import com.example.employee_payroll.model.SalaryHistory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface SalaryHistoryRepository
        extends JpaRepository<SalaryHistory, Long> {

    Page<SalaryHistory>
    findAllByEmployee_IdOrderByEffectiveFromDesc(
            Long employeeId,
            Pageable pageable
    );

    Optional<SalaryHistory>
    findByIdAndEmployee_Id(
            Long id,
            Long employeeId
    );

    Optional<SalaryHistory>
    findByEmployee_IdAndEffectiveFromLessThanEqualAndEffectiveToGreaterThanEqual(
            Long employeeId,
            LocalDate fromDate,
            LocalDate toDate
    );
}
