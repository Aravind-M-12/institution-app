package com.example.institution.dto;

import com.example.institution.entity.Institution;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public final class InstitutionDtos {

    private InstitutionDtos() {
    }

    public record CreateInstitutionRequest(
            @NotBlank String name,
            @NotBlank String code
    ) {
    }

    public record InstitutionResponse(
            Long id,
            String name,
            String code,
            Instant createdAt
    ) {
        public static InstitutionResponse from(Institution entity) {
            return new InstitutionResponse(
                    entity.getId(),
                    entity.getName(),
                    entity.getCode(),
                    entity.getCreatedAt()
            );
        }
    }
}
