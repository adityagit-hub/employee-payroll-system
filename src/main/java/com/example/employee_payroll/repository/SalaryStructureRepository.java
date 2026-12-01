package com.example.employee_payroll.repository;

import com.example.employee_payroll.model.SalaryStructure;
import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SalaryStructureRepository
        extends JpaRepository<SalaryStructure, Long> {

    Optional<SalaryStructure> findByEmployee_Id(
            Long employeeId
    );

    boolean existsByEmployee_Id(
            Long employeeId
    );

    Optional<SalaryStructure> findByEmployee_IdAndEmployee_DeletedFalse(
            Long employeeId
    );

    Optional<SalaryStructure> findByIdAndEmployee_DeletedFalse(
            Long id
    );

    Page<SalaryStructure> findAllByEmployee_DeletedFalse(
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s
            FROM SalaryStructure s
            WHERE s.id = :id
            AND s.employee.deleted = false
            """)
    Optional<SalaryStructure> findByIdForUpdate(
            @Param("id") Long id
    );
}