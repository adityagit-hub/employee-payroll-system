package com.example.employee_payroll.repository;

import com.example.employee_payroll.model.Employee;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository
extends JpaRepository<Employee,Long> {

    //checks whether email exists
    boolean existsByEmail(String email);

    //checks whether email exists with some other id
    boolean existsByEmailAndIdNot(String email,Long id);

    //fetch employee by id who are not deleted
    Optional<Employee> findByIdAndDeletedFalse(Long id);

    //fetch employees only if they are not deleted
    // Fetch all employees who are not deleted
    List<Employee> findAllByDeletedFalse();
    Page<Employee> findAllByDeletedFalse(Pageable pageable);

    @Query("""
            SELECT e FROM Employee e
            JOIN e.department d
            WHERE e.deleted = false
            AND (
            LOWER(e.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(e.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(e.jobTitle) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            """)
    Page<Employee> searchEmployees(
            @Param("keyword") String keyword,
            Pageable pageable
    );

    Page<Employee> findAllByDepartment_IdAndDeletedFalse(
            Long departmentId,
            Pageable pageable
    );

    //count the no of employyes by dept
    Long countByDepartment_IdAndDeletedFalse(Long departmentId);
}
