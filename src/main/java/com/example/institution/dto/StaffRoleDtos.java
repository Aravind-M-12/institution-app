package com.example.institution.dto;

import com.example.institution.entity.StaffRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public final class StaffRoleDtos {

    private StaffRoleDtos() {
    }

    public record CreateStaffRoleRequest(
            @NotBlank String staffName,
            @NotBlank @Email String staffEmail,
            @NotBlank String roleName
    ) {
    }

    public record StaffRoleResponse(
            Long id,
            Long institutionId,
            String staffName,
            String staffEmail,
            String roleName,
            Instant createdAt
    ) {
        public static StaffRoleResponse from(StaffRole entity) {
            return new StaffRoleResponse(
                    entity.getId(),
                    entity.getInstitution().getId(),
                    entity.getStaffName(),
                    entity.getStaffEmail(),
                    entity.getRoleName(),
                    entity.getCreatedAt()
            );
        }
    }
}
