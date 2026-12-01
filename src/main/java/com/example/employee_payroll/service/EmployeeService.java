package com.example.employee_payroll.service;

import com.example.employee_payroll.dto.EmployeeRequest;
import com.example.employee_payroll.dto.EmployeeResponse;
import com.example.employee_payroll.exception.DuplicateResourceException;
import com.example.employee_payroll.exception.InvalidStatusTransitionException;
import com.example.employee_payroll.exception.ResourceNotFoundException;
import com.example.employee_payroll.model.Department;
import com.example.employee_payroll.model.Employee;
import com.example.employee_payroll.model.EmployeeStatus;
import com.example.employee_payroll.repository.DepartmentRepository;
import com.example.employee_payroll.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;


@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "firstName",
            "lastName",
            "email",
            "department",
            "jobTitle",
            "joiningDate"
    );

    public EmployeeService(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }


    private Employee toEntity(EmployeeRequest request) {

        Employee employee = new Employee();

        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(normalizeEmail(request.email()));
        employee.setPhone(request.phone());

        Department department =
                getActiveDepartment(request.departmentId());
        employee.setDepartment(department);

        employee.setJobTitle(request.jobTitle().trim());
        employee.setJoiningDate(request.joiningDate());
        employee.setEmploymentStatus(request.employmentStatus());

        return employee;
    }

    //convert employee entity into employeeResponse( sending the data to the client using DTO)
    private EmployeeResponse toResponse(Employee employee) {

        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getDepartment().getId(),
                employee.getDepartment().getName(),
                employee.getJobTitle(),
                employee.getJoiningDate(),
                employee.getEmploymentStatus()
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    //add employee, receives the employee details and gets saved to database
    public EmployeeResponse addEmployee(EmployeeRequest request) {

        String email = normalizeEmail(request.email());

        if (employeeRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Employee already exists with Email: " + email);
        }

        Employee employee = toEntity(request);
        employee.setEmail(email);

        Employee savedEmployee = employeeRepository.save(employee);

        return toResponse(savedEmployee);
    }

    //display all employees in List format
    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAllByDeletedFalse();
    }


    //get employee info using id
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {

        Employee employee = employeeRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Employee not found with ID: " + id));

        return toResponse(employee);
    }

    //Search, Pagination and sorting

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(
            String keyword,
            int page,
            int size,
            String sortBy,
            String direction) {
//validate page number
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }
//validate page size
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }
//validate soring fields
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field: " + sortBy
            );
        }
//validate soring directions
        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Direction must be either ASC or DESC"
            );
        }

        String actualSortField = sortBy.equals("department")
                ? "department.name"
                : sortBy;

        // Create pagination and sorting configuration
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, actualSortField)
        );

        // Normalize search keyword
        String searchKeyword = keyword == null
                || keyword.isBlank()
                ? null
                : keyword.trim();

        if (searchKeyword == null) {
            return employeeRepository.findAllByDeletedFalse(pageable)
                    .map(this::toResponse);
        }

        return employeeRepository.searchEmployees(searchKeyword, pageable)
                .map(this::toResponse);
    }

    //Update employee using id and sending the updated details
    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {

        Employee employee = employeeRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Employee not found with ID: " + id));

        String email = normalizeEmail(request.email());

        if (employeeRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateResourceException(
                    "Email already belongs to another employee"
            );
        }
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(email);
        employee.setPhone(request.phone());

        if (employee.getDepartment().getId().equals(request.departmentId())) {

            Department department = getActiveDepartment(request.departmentId());

            employee.setDepartment(department);
        }

        employee.setJobTitle(request.jobTitle().trim());
        employee.setJoiningDate(request.joiningDate());
        employee.setEmploymentStatus(request.employmentStatus());

        return toResponse(employeeRepository.save(employee));
    }

    //delete employees by id
    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with ID: " + id
                        )
                );

        employee.setDeleted(true);

        employeeRepository.save(employee);
    }

    @Transactional
    public EmployeeResponse updateEmployeeStatus(
            Long id,
            EmployeeStatus newStatus
    ) {

        Employee employee = employeeRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Employee not found with ID: " + id));

        EmployeeStatus currentStatus = employee.getEmploymentStatus();

        boolean allowed = switch (currentStatus) {
            case ACTIVE ->
                    newStatus == EmployeeStatus.ACTIVE || newStatus == EmployeeStatus.INACTIVE || newStatus == EmployeeStatus.ON_LEAVE;

            case ON_LEAVE ->
                    newStatus == EmployeeStatus.ON_LEAVE || newStatus == EmployeeStatus.ACTIVE || newStatus == EmployeeStatus.INACTIVE;

            case INACTIVE -> newStatus == EmployeeStatus.INACTIVE || newStatus == EmployeeStatus.ACTIVE;
        };

        if (!allowed) {
            throw new InvalidStatusTransitionException(
                    "Cannot change employee status from " + currentStatus + " to " + newStatus
            );
        }

        employee.setEmploymentStatus(newStatus);

        return toResponse(employeeRepository.save(employee));
    }

    private Department getActiveDepartment(Long departmentId) {

        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + departmentId));

        if (!department.isActive()) {
            throw new IllegalArgumentException(
                    "Cannot assign employee to an inactive department"
            );
        }
        return department;
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getEmployeesByDepartment(Long departmentId, int page, int size) {

        //validate page number
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        //validate page size
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        // Check whether the department exists
        if (!departmentRepository.existsById(departmentId)) {
            throw new ResourceNotFoundException(
                    "Department not found with ID: " + departmentId
            );
        }

        Pageable pageable = PageRequest.of(page,
                size,
                Sort.by(Sort.Direction.ASC, "id"));

        return employeeRepository.findAllByDepartment_IdAndDeletedFalse(departmentId, pageable)
                .map(this::toResponse);
    }
}
