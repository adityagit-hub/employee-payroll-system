
package com.example.employee_payroll.service;

import com.example.employee_payroll.dto.*;
import com.example.employee_payroll.exception.DuplicateResourceException;
import com.example.employee_payroll.exception.ResourceNotFoundException;
import com.example.employee_payroll.model.Employee;
import com.example.employee_payroll.model.SalaryHistory;
import com.example.employee_payroll.model.SalaryStructure;
import com.example.employee_payroll.repository.EmployeeRepository;
import com.example.employee_payroll.repository.SalaryHistoryRepository;
import com.example.employee_payroll.repository.SalaryStructureRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Service
public class SalaryStructureService {

    private final SalaryStructureRepository salaryStructureRepository;
    private final EmployeeRepository employeeRepository;
    private final SalaryHistoryRepository salaryHistoryRepository;

    public SalaryStructureService(
            SalaryStructureRepository salaryStructureRepository,
            EmployeeRepository employeeRepository, SalaryHistoryRepository salaryHistoryRepository) {

        this.salaryStructureRepository =
                salaryStructureRepository;

        this.employeeRepository =
                employeeRepository;
        this.salaryHistoryRepository = salaryHistoryRepository;
    }

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "employeeId",
            "employeeName",
            "basicSalary",
            "effectiveFrom",
            "createdAt",
            "updatedAt"
    );


    private BigDecimal calculateGrossSalary(SalaryStructure salaryStructure) {

        return salaryStructure.getBasicSalary()
                .add(salaryStructure.getHra())
                .add(salaryStructure.getTransportAllowance())
                .add(salaryStructure.getMedicalAllowance())
                .add(salaryStructure.getOtherAllowances());
    }


    private BigDecimal calculateTotalDeductions(SalaryStructure salaryStructure) {

        return salaryStructure.getProvidentFund()
                .add(salaryStructure.getProfessionalTax())
                .add(salaryStructure.getIncomeTax())
                .add(salaryStructure.getOtherDeductions());
    }


    private BigDecimal calculateNetSalary(
            SalaryStructure salaryStructure) {

        BigDecimal grossSalary =
                calculateGrossSalary(salaryStructure);

        BigDecimal totalDeductions =
                calculateTotalDeductions(salaryStructure);

        return grossSalary.subtract(totalDeductions);
    }


    private void validateSalaryAmounts(
            SalaryStructure salaryStructure) {

        BigDecimal grossSalary =
                calculateGrossSalary(salaryStructure);

        BigDecimal totalDeductions =
                calculateTotalDeductions(salaryStructure);

        if (totalDeductions.compareTo(grossSalary) > 0) {

            throw new IllegalArgumentException(
                    "Total deductions cannot exceed gross salary"
            );
        }
    }

    private Employee getEmployee(Long employeeId) {

        return employeeRepository
                .findByIdAndDeletedFalse(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with ID: "
                                        + employeeId
                        )
                );
    }

    private SalaryStructure findSalaryStructure(Long id) {

        return salaryStructureRepository
                .findByIdAndEmployee_DeletedFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Salary structure not found with ID: "
                                        + id
                        )
                );
    }

  //  Validate effective date
    private void validateEffectiveDate(
            LocalDate effectiveFrom,
            Employee employee) {

        if (effectiveFrom.isBefore(
                employee.getJoiningDate())) {

            throw new IllegalArgumentException(
                    "Salary effective date cannot be before employee joining date"
            );
        }

        if (effectiveFrom.isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Future-dated salary structures are not supported yet"
            );
        }
    }

    private SalaryStructure toEntity(
            SalaryStructureRequest request,
            Employee employee) {

        SalaryStructure salaryStructure =
                new SalaryStructure();

        salaryStructure.setEmployee(employee);

        updateSalaryFields(salaryStructure, request);

        return salaryStructure;
    }

    private void updateSalaryFields(
            SalaryStructure salaryStructure,
            SalaryStructureRequest request) {

        // Earnings

        salaryStructure.setBasicSalary(
                request.basicSalary()
        );

        salaryStructure.setHra(
                request.hra()
        );

        salaryStructure.setTransportAllowance(
                request.transportAllowance()
        );

        salaryStructure.setMedicalAllowance(
                request.medicalAllowance()
        );

        salaryStructure.setOtherAllowances(
                request.otherAllowances()
        );

        // Deductions

        salaryStructure.setProvidentFund(
                request.providentFund()
        );

        salaryStructure.setProfessionalTax(
                request.professionalTax()
        );

        salaryStructure.setIncomeTax(
                request.incomeTax()
        );

        salaryStructure.setOtherDeductions(
                request.otherDeductions()
        );

        salaryStructure.setEffectiveFrom(
                request.effectiveFrom()
        );
    }


    @Transactional
    public SalaryStructureResponse createSalaryStructure(SalaryStructureRequest request){

        Employee employee= getEmployee(request.employeeId());


        if (salaryStructureRepository.existsByEmployee_Id(
                employee.getId())) {

            throw new DuplicateResourceException(
                    "Employee already has a salary structure"
            );
        }

        validateEffectiveDate(
                request.effectiveFrom(),
                employee
        );

        SalaryStructure salaryStructure =
                toEntity(request, employee);

        validateSalaryAmounts(salaryStructure);

        SalaryStructure savedSalary =
                salaryStructureRepository.saveAndFlush(
                        salaryStructure
                );

        return toResponse(savedSalary);
    }

    @Transactional(readOnly = true)
    public SalaryStructureResponse getSalaryStructureById(
            Long id) {

        SalaryStructure salaryStructure =
                findSalaryStructure(id);

        return toResponse(salaryStructure);
    }


    @Transactional(readOnly = true)
    public SalaryStructureResponse getSalaryStructureByEmployeeId(
            Long employeeId) {

        getEmployee(employeeId);

        SalaryStructure salaryStructure =
                salaryStructureRepository
                        .findByEmployee_IdAndEmployee_DeletedFalse(
                                employeeId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Salary structure not found for employee ID: "
                                                + employeeId
                                )
                        );

        return toResponse(salaryStructure);
    }

    // 15. Convert entity into response DTO

    private SalaryStructureResponse toResponse(
            SalaryStructure salaryStructure) {

        Employee employee = salaryStructure.getEmployee();

        String employeeName =
                employee.getFirstName()
                        + " "
                        + employee.getLastName();

        return new SalaryStructureResponse(

                salaryStructure.getId(),
                employee.getId(),
                employeeName,
                employee.getDepartment().getName(),

                salaryStructure.getBasicSalary(),
                salaryStructure.getHra(),
                salaryStructure.getTransportAllowance(),
                salaryStructure.getMedicalAllowance(),
                salaryStructure.getOtherAllowances(),

                salaryStructure.getProvidentFund(),
                salaryStructure.getProfessionalTax(),
                salaryStructure.getIncomeTax(),
                salaryStructure.getOtherDeductions(),

                calculateGrossSalary(salaryStructure),
                calculateTotalDeductions(salaryStructure),
                calculateNetSalary(salaryStructure),

                salaryStructure.getEffectiveFrom(),
                salaryStructure.getCreatedAt(),
                salaryStructure.getUpdatedAt()
        );
    }

    @Transactional(readOnly = true)
    public Page<SalaryStructureResponse> getAllSalaryStructures(
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        if (sortBy == null ||
                !ALLOWED_SORT_FIELDS.contains(sortBy)) {

            throw new IllegalArgumentException(
                    "Invalid sort field: " + sortBy
            );
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(
                    direction
            );
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Sort direction must be ASC or DESC"
            );
        }

        Sort sort = switch (sortBy) {

            case "employeeId" ->
                    Sort.by(sortDirection, "employee.id");

            case "employeeName" ->
                    Sort.by(
                            sortDirection,
                            "employee.firstName",
                            "employee.lastName"
                    );

            default ->
                    Sort.by(sortDirection, sortBy);
        };

        // Stable sorting when multiple records have equal values

        if (!sortBy.equals("id")) {
            sort = sort.and(
                    Sort.by(Sort.Direction.ASC, "id")
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                sort
        );

        return salaryStructureRepository
                .findAllByEmployee_DeletedFalse(pageable)
                .map(this::toResponse);
    }


    @Transactional
    public SalaryStructureResponse reviseSalaryStructure(
            Long id,
            SalaryRevisionRequest request) {

        // 1. Retrieve and lock current salary

        SalaryStructure currentSalary =
                salaryStructureRepository
                        .findByIdForUpdate(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Salary structure not found with ID: "
                                                + id
                                )
                        );

        Employee employee = currentSalary.getEmployee();

        SalaryStructureRequest newSalary = request.salary();

        // 2. Prevent employee reassignment

        if (!employee.getId().equals(
                newSalary.employeeId())) {

            throw new IllegalArgumentException(
                    "Cannot change employee associated with salary structure"
            );
        }

        // 3. Validate effective date

        validateEffectiveDate(
                newSalary.effectiveFrom(),
                employee
        );

        if (!newSalary.effectiveFrom().isAfter(
                currentSalary.getEffectiveFrom())) {

            throw new IllegalArgumentException(
                    "Revision effective date must be after current salary effective date"
            );
        }

        // 4. Validate proposed salary amounts

        SalaryStructure proposedSalary =
                toEntity(newSalary, employee);

        validateSalaryAmounts(proposedSalary);

        // 5. Calculate old salary end date

        LocalDate effectiveTo =
                newSalary.effectiveFrom().minusDays(1);

        // 6. Preserve previous salary

        SalaryHistory history = new SalaryHistory(
                currentSalary,
                effectiveTo,
                request.revisionReason()
        );

        salaryHistoryRepository.save(history);

        // 7. Update current salary

        updateSalaryFields(currentSalary, newSalary);

        SalaryStructure updatedSalary =
                salaryStructureRepository.saveAndFlush(
                        currentSalary
                );

        // 8. Return revised salary

        return toResponse(updatedSalary);
    }


    @Transactional(readOnly = true)
    public Page<SalaryHistoryResponse> getSalaryHistory(
            Long employeeId,
            int page,
            int size) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        // Verify employee exists and is not deleted

        getEmployee(employeeId);

        Pageable pageable = PageRequest.of(page, size);

        return salaryHistoryRepository
                .findAllByEmployee_IdOrderByEffectiveFromDesc(
                        employeeId,
                        pageable
                )
                .map(this::toHistoryResponse);
    }

    @Transactional(readOnly = true)
    public SalaryHistoryResponse getSalaryHistoryById(
            Long employeeId,
            Long historyId) {

        getEmployee(employeeId);

        SalaryHistory history = salaryHistoryRepository
                .findByIdAndEmployee_Id(
                        historyId,
                        employeeId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Salary history not found with ID: "
                                        + historyId
                        )
                );

        return toHistoryResponse(history);
    }

    private SalaryHistoryResponse toHistoryResponse(
            SalaryHistory history) {

        return new SalaryHistoryResponse(

                history.getId(),

                history.getEmployee().getId(),

                SalarySnapshotResponse.from(
                        history.getSalarySnapshot()
                ),

                history.getEffectiveFrom(),
                history.getEffectiveTo(),

                history.getRevisionReason(),

                history.getArchivedAt()
        );
    }

}
