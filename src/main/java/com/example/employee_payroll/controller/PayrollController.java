package com.example.employee_payroll.controller;

import com.example.employee_payroll.dto.PayrollRequest;
import com.example.employee_payroll.dto.PayrollResponse;
import com.example.employee_payroll.dto.PayrollStatusUpdateRequest;
import com.example.employee_payroll.service.PayrollService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payrolls")
public class PayrollController {

    private final PayrollService payrollService;

    public PayrollController(
            PayrollService payrollService) {

        this.payrollService = payrollService;
    }

    @PostMapping
    public ResponseEntity<PayrollResponse> generatePayroll(
            @Valid @RequestBody PayrollRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(payrollService.generatePayroll(request));
    }

    @GetMapping
    public ResponseEntity<Page<PayrollResponse>> getAllPayrolls(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                payrollService.getAllPayrolls(page, size)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<PayrollResponse> getPayrollById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                payrollService.getPayrollById(id)
        );
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<Page<PayrollResponse>> getEmployeePayrolls(
            @PathVariable Long employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                payrollService.getEmployeePayrolls(
                        employeeId,
                        page,
                        size
                )
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PayrollResponse> updatePayrollStatus(
            @PathVariable Long id,
            @Valid @RequestBody PayrollStatusUpdateRequest request) {

        return ResponseEntity.ok(
                payrollService.updatePayrollStatus(
                        id,
                        request.status()
                )
        );
    }
}