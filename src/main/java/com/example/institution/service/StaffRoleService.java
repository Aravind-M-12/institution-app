package com.example.institution.service;

import com.example.institution.dto.StaffRoleDtos.CreateStaffRoleRequest;
import com.example.institution.dto.StaffRoleDtos.StaffRoleResponse;
import com.example.institution.entity.Institution;
import com.example.institution.entity.StaffRole;
import com.example.institution.exception.ResourceNotFoundException;
import com.example.institution.repository.StaffRoleRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StaffRoleService {

    private final StaffRoleRepository staffRoleRepository;
    private final InstitutionService institutionService;

    public StaffRoleService(StaffRoleRepository staffRoleRepository, InstitutionService institutionService) {
        this.staffRoleRepository = staffRoleRepository;
        this.institutionService = institutionService;
    }

    @Transactional
    public StaffRoleResponse create(Long institutionId, CreateStaffRoleRequest request) {
        Institution institution = institutionService.getInstitutionOrThrow(institutionId);
        StaffRole staffRole = new StaffRole(
                institution,
                request.staffName(),
                request.staffEmail(),
                request.roleName()
        );
        return StaffRoleResponse.from(staffRoleRepository.save(staffRole));
    }

    public List<StaffRoleResponse> findAllForInstitution(Long institutionId) {
        institutionService.getInstitutionOrThrow(institutionId);
        return staffRoleRepository.findAllByInstitutionId(institutionId).stream()
                .map(StaffRoleResponse::from)
                .toList();
    }

    public StaffRoleResponse findByIdForInstitution(Long staffRoleId, Long institutionId) {
        StaffRole staffRole = staffRoleRepository.findByIdAndInstitutionId(staffRoleId, institutionId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff role not found: " + staffRoleId));
        return StaffRoleResponse.from(staffRole);
    }
}
