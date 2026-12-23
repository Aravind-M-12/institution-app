package com.example.institution.service;

import com.example.institution.dto.CourseDtos.CourseResponse;
import com.example.institution.dto.CourseDtos.CreateCourseRequest;
import com.example.institution.entity.Course;
import com.example.institution.entity.Institution;
import com.example.institution.exception.ResourceNotFoundException;
import com.example.institution.repository.CourseRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final InstitutionService institutionService;

    public CourseService(CourseRepository courseRepository, InstitutionService institutionService) {
        this.courseRepository = courseRepository;
        this.institutionService = institutionService;
    }

    @Transactional
    public CourseResponse create(Long institutionId, CreateCourseRequest request) {
        Institution institution = institutionService.getInstitutionOrThrow(institutionId);
        Course course = new Course(institution, request.name(), request.code(), request.type());
        return CourseResponse.from(courseRepository.save(course));
    }

    public List<CourseResponse> findAllForInstitution(Long institutionId) {
        institutionService.getInstitutionOrThrow(institutionId);
        return courseRepository.findAllByInstitutionId(institutionId).stream()
                .map(CourseResponse::from)
                .toList();
    }

    public CourseResponse findByIdForInstitution(Long courseId, Long institutionId) {
        Course course = courseRepository.findByIdAndInstitutionId(courseId, institutionId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + courseId));
        return CourseResponse.from(course);
    }

    @Transactional
    public void deleteForInstitution(Long courseId, Long institutionId) {
        Course course = courseRepository.findByIdAndInstitutionId(courseId, institutionId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + courseId));
        courseRepository.delete(course);
    }
}
