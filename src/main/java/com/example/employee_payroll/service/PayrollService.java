package com.example.employee_payroll.service;

import com.example.employee_payroll.dto.PayrollRequest;
import com.example.employee_payroll.dto.PayrollResponse;
import com.example.employee_payroll.dto.SalarySnapshotResponse;

import com.example.employee_payroll.exception.DuplicateResourceException;
import com.example.employee_payroll.exception.ResourceNotFoundException;

import com.example.employee_payroll.model.*;
import com.example.employee_payroll.repository.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

@Service
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;
    private final SalaryStructureRepository salaryStructureRepository;
    private final SalaryHistoryRepository salaryHistoryRepository;

    public PayrollService(
            PayrollRepository payrollRepository,
            EmployeeRepository employeeRepository,
            SalaryStructureRepository salaryStructureRepository,
            SalaryHistoryRepository salaryHistoryRepository) {

        this.payrollRepository = payrollRepository;
        this.employeeRepository = employeeRepository;
        this.salaryStructureRepository = salaryStructureRepository;
        this.salaryHistoryRepository = salaryHistoryRepository;
    }

    // Generate monthly payroll

    @Transactional
    public PayrollResponse generatePayroll(
            PayrollRequest request) {

        YearMonth period = YearMonth.of(
                request.year(),
                request.month()
        );

        LocalDate payrollMonth = period.atDay(1);
        LocalDate periodEnd = period.atEndOfMonth();

        if (period.isAfter(YearMonth.now())) {
            throw new IllegalArgumentException(
                    "Cannot generate payroll for a future month"
            );
        }

        Employee employee = employeeRepository
                .findByIdAndDeletedFalse(request.employeeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found"
                        )
                );

        if (employee.getEmploymentStatus()
                == EmployeeStatus.INACTIVE) {

            throw new IllegalArgumentException(
                    "Employee is inactive"
            );
        }

        if (employee.getJoiningDate().isAfter(periodEnd)) {

            throw new IllegalArgumentException(
                    "Employee has not joined during this period"
            );
        }

        if (payrollRepository
                .existsByEmployee_IdAndPayrollMonth(
                        employee.getId(),
                        payrollMonth)) {

            throw new DuplicateResourceException(
                    "Payroll already exists for this month"
            );
        }

        SalaryStructure salary = salaryStructureRepository
                .findByEmployee_IdAndEmployee_DeletedFalse(employee.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Salary structure not found"
                        )
                );

        SalarySnapshot snapshot;

        if (!salary.getEffectiveFrom().isAfter(periodEnd)) {

            snapshot = SalarySnapshot.from(salary);

        } else {

            SalaryHistory history = salaryHistoryRepository
                    .findByEmployee_IdAndEffectiveFromLessThanEqualAndEffectiveToGreaterThanEqual(
                            employee.getId(),
                            periodEnd,
                            periodEnd
                    )
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Applicable salary not found"
                            )
                    );

            snapshot = history.getSalarySnapshot();
        }

        Payroll payroll = new Payroll(
                employee,
                payrollMonth,
                snapshot
        );

        return toResponse(
                payrollRepository.save(payroll)
        );
    }

    // Retrieve payroll by ID

    @Transactional(readOnly = true)
    public PayrollResponse getPayrollById(Long id) {

        return toResponse(getPayroll(id));
    }

    // Retrieve all payrolls

    @Transactional(readOnly = true)
    public Page<PayrollResponse> getAllPayrolls(
            int page,
            int size) {

        return payrollRepository
                .findAll(createPageRequest(page, size))
                .map(this::toResponse);
    }

    // Retrieve employee payroll history

    @Transactional(readOnly = true)
    public Page<PayrollResponse> getEmployeePayrolls(
            Long employeeId,
            int page,
            int size) {

        if (!employeeRepository.existsById(employeeId)) {

            throw new ResourceNotFoundException(
                    "Employee not found"
            );
        }

        return payrollRepository
                .findAllByEmployee_IdOrderByPayrollMonthDesc(
                        employeeId,
                        createPageRequest(page, size)
                )
                .map(this::toResponse);
    }

    // Update payroll status

    @Transactional
    public PayrollResponse updatePayrollStatus(
            Long id,
            PayrollStatus status) {

        Payroll payroll = getPayroll(id);

        PayrollStatus currentStatus = payroll.getStatus();

        if (currentStatus == status) {
            return toResponse(payroll);
        }

        if (currentStatus == PayrollStatus.GENERATED
                && status == PayrollStatus.APPROVED) {

            payroll.setStatus(PayrollStatus.APPROVED);
            payroll.setApprovedAt(LocalDateTime.now());

        } else if (currentStatus == PayrollStatus.APPROVED
                && status == PayrollStatus.PAID) {

            payroll.setStatus(PayrollStatus.PAID);
            payroll.setPaidAt(LocalDateTime.now());

        } else {

            throw new IllegalArgumentException(
                    "Invalid payroll status transition"
            );
        }

        return toResponse(
                payrollRepository.save(payroll)
        );
    }

    // Helper: Retrieve payroll entity

    private Payroll getPayroll(Long id) {

        return payrollRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payroll not found with ID: " + id
                        )
                );
    }

    // Helper: Pagination

    private PageRequest createPageRequest(
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new IllegalArgumentException(
                    "Invalid pagination parameters"
            );
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "payrollMonth", "id")
        );
    }

    // Helper: Entity to DTO mapping

    private PayrollResponse toResponse(Payroll payroll) {

        return new PayrollResponse(

                payroll.getId(),
                payroll.getEmployee().getId(),

                payroll.getEmployeeName(),
                payroll.getDepartmentName(),

                payroll.getPayrollMonth(),

                SalarySnapshotResponse.from(
                        payroll.getSalarySnapshot()
                ),

                payroll.getStatus(),
                payroll.getGeneratedAt(),
                payroll.getApprovedAt(),
                payroll.getPaidAt()
        );
    }
}