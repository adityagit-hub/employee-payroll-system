package com.example.employee_payroll.service;

import com.example.employee_payroll.dto.DepartmentEmployeeCountResponse;
import com.example.employee_payroll.dto.DepartmentRequest;
import com.example.employee_payroll.dto.DepartmentResponse;
import com.example.employee_payroll.dto.DepartmentSummaryResponse;

import com.example.employee_payroll.exception.DepartmentInUseException;
import com.example.employee_payroll.exception.DuplicateResourceException;
import com.example.employee_payroll.exception.ResourceNotFoundException;

import com.example.employee_payroll.model.Department;

import com.example.employee_payroll.repository.DepartmentRepository;
import com.example.employee_payroll.repository.EmployeeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    //convert deptreq to entity
    public Department toEntity(DepartmentRequest request){

        Department department=new Department();

        department.setName(request.name());
        department.setDescription(request.description());
        department.setActive(true);

        return department;
    }

    //convert dept entity into deptresp
    public DepartmentResponse toResponse(Department department){

        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getDescription(),
                department.isActive()
        );
    }

    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request){

        if(departmentRepository.existsByNameIgnoreCase(request.name())){
            throw new DuplicateResourceException("Dept already exists: "+request.name());
        }

        Department dept=toEntity(request);

        Department savedDepartment= departmentRepository.save(dept);

        return toResponse(savedDepartment);
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments(){

        return departmentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();

    }

    public DepartmentResponse getDepartmentById(Long id){

        Department department=departmentRepository.findById(id)
                .orElseThrow(()->
                        new ResourceNotFoundException("Dept not found with id "+id));

        return toResponse(department);
    }

    @Transactional
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request){

        Department department=departmentRepository.findById(id)
                .orElseThrow(()->
                        new ResourceNotFoundException("Dept not found with id: " + id));

        // Check whether another department already uses this name
        departmentRepository.findByNameIgnoreCase(request.name())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Department already exists: " + request.name()
                    );
                });

        department.setName(request.name());
        department.setDescription(request.description());

        Department updatedDepartment = departmentRepository.save(department);

        return toResponse(updatedDepartment);
    }



    @Transactional
    public DepartmentResponse deactivateDepartment(Long id) {

        // Step 1: Check whether the department exists
        Department department = departmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found with ID: " + id
                        )
                );

        // Step 2: Check whether it is already inactive
        if (!department.isActive()) {
            throw new IllegalArgumentException(
                    "Department is already inactive"
            );
        }

        // Step 3: Count assigned employees
        long employeeCount = employeeRepository
                .countByDepartment_IdAndDeletedFalse(id);

        // Step 4: Prevent deactivation if employees exist
        if (employeeCount > 0) {
            throw new DepartmentInUseException(
                    "Cannot deactivate department "
                            + department.getName()
                            + " because it has "
                            + employeeCount
                            + " assigned employee(s)"
            );
        }

        // Step 5: Deactivate the department
        department.setActive(false);

        Department updatedDepartment =
                departmentRepository.save(department);

        return toResponse(updatedDepartment);
    }


    //get employee count
    @Transactional(readOnly = true)
    public DepartmentEmployeeCountResponse getEmployeeCount(
            Long departmentId) {

        Department department = departmentRepository
                .findById(departmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found with ID: "
                                        + departmentId
                        )
                );

        long employeeCount = employeeRepository
                .countByDepartment_IdAndDeletedFalse(departmentId);

        return new DepartmentEmployeeCountResponse(
                department.getId(),
                department.getName(),
                employeeCount
        );
    }
//dept summaries
    @Transactional(readOnly = true)
    public List<DepartmentSummaryResponse> getDepartmentSummaries() {

        return departmentRepository.findDepartmentSummaries();
    }

//get active depts
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getActiveDepartments() {

        return departmentRepository
                .findAllByActiveTrueOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public DepartmentResponse reactivateDepartment(Long id){

        Department department=departmentRepository.findById(id)
                .orElseThrow(()->
                        new ResourceNotFoundException(
                                "Department not found with ID: "+id)
                );

        if(department.isActive()){
            throw new IllegalArgumentException("Department is already active");
        }

        department.setActive(true);

        Department updatedDepartment=departmentRepository.save(department);

        return toResponse(department);

    }
}
