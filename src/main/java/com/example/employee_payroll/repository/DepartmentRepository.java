package com.example.employee_payroll.repository;

import com.example.employee_payroll.dto.DepartmentSummaryResponse;
import com.example.employee_payroll.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department,Long> {

    // Check whether a department name already exists
    boolean existsByNameIgnoreCase(String name);

    // Find a department using its name
    Optional<Department> findByNameIgnoreCase(String name);


    @Query("""
    SELECT new com.example.employee_payroll.dto.DepartmentSummaryResponse(
        d.id,
        d.name,
        d.description,
        d.active,
        COUNT(e.id)
    )
    FROM Department d
    LEFT JOIN d.employees e ON e.deleted = false
    GROUP BY d.id, d.name, d.description, d.active
    ORDER BY d.name ASC
    """)
    List<DepartmentSummaryResponse> findDepartmentSummaries();

    List<Department> findAllByActiveTrueOrderByNameAsc();

}
