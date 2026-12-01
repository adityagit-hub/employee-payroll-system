package com.example.employee_payroll.controller;

import com.example.employee_payroll.dto.*;
import com.example.employee_payroll.service.DepartmentService;
import com.example.employee_payroll.service.EmployeeService;
import com.example.employee_payroll.dto.DepartmentSummaryResponse;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final EmployeeService employeeService;

    public DepartmentController(DepartmentService departmentService, EmployeeService employeeService) {
        this.departmentService = departmentService;
        this.employeeService = employeeService;
    }

    //create new dept
    @PostMapping
    public ResponseEntity<DepartmentResponse> createDepartment(@Valid @RequestBody DepartmentRequest request){

        DepartmentResponse response= departmentService.createDepartment(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    //get all depts
    @GetMapping
    public ResponseEntity<List<DepartmentResponse>> getAllDepartments(){

        return ResponseEntity.ok(departmentService.getAllDepartments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponse> getDepartmentById(@PathVariable Long id){

        return ResponseEntity.ok(departmentService.getDepartmentById(id));
    }


    @PutMapping("/{id}")
    public ResponseEntity<DepartmentResponse> updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody DepartmentRequest request) {

        return ResponseEntity.ok(
                departmentService.updateDepartment(id, request)
        );
    }


    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<DepartmentResponse> deactivateDepartment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                departmentService.deactivateDepartment(id)
        );
    }

    @GetMapping("/{id}/employees")
    public ResponseEntity<Page<EmployeeResponse>> getEmployeesByDepartment(@PathVariable Long id,
                                                                           @RequestParam(defaultValue = "0")int page,
                                                                           @RequestParam(defaultValue = "10") int size){

        return ResponseEntity.ok(
                employeeService.getEmployeesByDepartment(
                        id,
                        page,
                        size
                )
        );
    }


    @GetMapping("/{id}/employee-count")
    public ResponseEntity<DepartmentEmployeeCountResponse> getEmployeeCount(@PathVariable Long id) {

        return ResponseEntity.ok(
                departmentService.getEmployeeCount(id)
        );
    }


    @GetMapping("/summary")
    public ResponseEntity<List<DepartmentSummaryResponse>>
    getDepartmentSummaries() {

        return ResponseEntity.ok(
                departmentService.getDepartmentSummaries()
        );
    }


    @GetMapping("/active")
    public ResponseEntity<List<DepartmentResponse>>
    getActiveDepartments() {

        return ResponseEntity.ok(
                departmentService.getActiveDepartments()
        );
    }

    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<DepartmentResponse> reactivateDepartment(@PathVariable Long id){

        return ResponseEntity.ok(departmentService.reactivateDepartment(id));
    }
}
