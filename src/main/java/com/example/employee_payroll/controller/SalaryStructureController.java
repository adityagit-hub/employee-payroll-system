
package com.example.employee_payroll.controller;

import com.example.employee_payroll.dto.SalaryHistoryResponse;
import com.example.employee_payroll.dto.SalaryRevisionRequest;
import com.example.employee_payroll.dto.SalaryStructureRequest;
import com.example.employee_payroll.dto.SalaryStructureResponse;
import com.example.employee_payroll.service.SalaryStructureService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/salary-structures")
public class SalaryStructureController {

    private final SalaryStructureService salaryStructureService;

    public SalaryStructureController(
            SalaryStructureService salaryStructureService) {

        this.salaryStructureService =
                salaryStructureService;
    }

    // 1. Create salary structure

    @PostMapping
    public ResponseEntity<SalaryStructureResponse>
    createSalaryStructure(
            @Valid
            @RequestBody
            SalaryStructureRequest request) {

        SalaryStructureResponse response =
                salaryStructureService
                        .createSalaryStructure(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Retrieve salary structure by ID

    @GetMapping("/{id}")
    public ResponseEntity<SalaryStructureResponse>
    getSalaryStructureById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                salaryStructureService
                        .getSalaryStructureById(id)
        );
    }

    // 3. Retrieve salary structure by employee ID

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<SalaryStructureResponse>
    getSalaryStructureByEmployeeId(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                salaryStructureService
                        .getSalaryStructureByEmployeeId(
                                employeeId
                        )
        );
    }

    // 4. Retrieve paginated salary structures

    @GetMapping
    public ResponseEntity<Page<SalaryStructureResponse>>
    getAllSalaryStructures(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "id")
            String sortBy,

            @RequestParam(defaultValue = "ASC")
            String direction) {

        return ResponseEntity.ok(
                salaryStructureService
                        .getAllSalaryStructures(
                                page,
                                size,
                                sortBy,
                                direction
                        )
        );
    }


// 1. Revise existing salary

    @PostMapping("/{id}/revisions")
    public ResponseEntity<SalaryStructureResponse>
    reviseSalaryStructure(

            @PathVariable Long id,

            @Valid @RequestBody
            SalaryRevisionRequest request) {

        return ResponseEntity.ok(
                salaryStructureService
                        .reviseSalaryStructure(id, request)
        );
    }

// 2. Retrieve employee salary history

    @GetMapping("/employee/{employeeId}/history")
    public ResponseEntity<Page<SalaryHistoryResponse>>
    getSalaryHistory(

            @PathVariable Long employeeId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return ResponseEntity.ok(
                salaryStructureService.getSalaryHistory(
                        employeeId,
                        page,
                        size
                )
        );
    }

// 3. Retrieve individual historical salary

    @GetMapping("/employee/{employeeId}/history/{historyId}")
    public ResponseEntity<SalaryHistoryResponse>
    getSalaryHistoryById(

            @PathVariable Long employeeId,

            @PathVariable Long historyId) {

        return ResponseEntity.ok(
                salaryStructureService.getSalaryHistoryById(
                        employeeId,
                        historyId
                )
        );
    }


}
