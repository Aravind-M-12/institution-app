package com.example.institution.dto;

import com.example.institution.entity.Course;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public final class CourseDtos {

    private CourseDtos() {
    }

    public record CreateCourseRequest(
            @NotBlank String name,
            @NotBlank String code,
            String type
    ) {
    }

    public record CourseResponse(
            Long id,
            Long institutionId,
            String name,
            String code,
            String type,
            Instant createdAt
    ) {
        public static CourseResponse from(Course entity) {
            return new CourseResponse(
                    entity.getId(),
                    entity.getInstitution().getId(),
                    entity.getName(),
                    entity.getCode(),
                    entity.getType(),
                    entity.getCreatedAt()
            );
        }
    }
}
