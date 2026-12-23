package com.example.institution.repository;

import com.example.institution.entity.Course;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findAllByInstitutionId(Long institutionId);

    Optional<Course> findByIdAndInstitutionId(Long id, Long institutionId);
}
