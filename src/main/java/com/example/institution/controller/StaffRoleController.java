package com.example.institution.controller;

import com.example.institution.dto.StaffRoleDtos.CreateStaffRoleRequest;
import com.example.institution.dto.StaffRoleDtos.StaffRoleResponse;
import com.example.institution.service.StaffRoleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff-roles")
public class StaffRoleController {

    private final StaffRoleService staffRoleService;

    public StaffRoleController(StaffRoleService staffRoleService) {
        this.staffRoleService = staffRoleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StaffRoleResponse create(
            @RequestHeader("X-Institution-Id") Long institutionId,
            @Valid @RequestBody CreateStaffRoleRequest request
    ) {
        return staffRoleService.create(institutionId, request);
    }

    @GetMapping
    public List<StaffRoleResponse> list(@RequestHeader("X-Institution-Id") Long institutionId) {
        return staffRoleService.findAllForInstitution(institutionId);
    }

    @GetMapping("/{id}")
    public StaffRoleResponse getById(
            @RequestHeader("X-Institution-Id") Long institutionId,
            @PathVariable Long id
    ) {
        return staffRoleService.findByIdForInstitution(id, institutionId);
    }
}
