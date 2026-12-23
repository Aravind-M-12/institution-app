package com.example.institution.controller;

import com.example.institution.dto.CourseDtos.CourseResponse;
import com.example.institution.dto.CourseDtos.CreateCourseRequest;
import com.example.institution.service.CourseService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse create(
            @RequestHeader("X-Institution-Id") Long institutionId,
            @Valid @RequestBody CreateCourseRequest request
    ) {
        return courseService.create(institutionId, request);
    }

    @GetMapping
    public List<CourseResponse> list(@RequestHeader("X-Institution-Id") Long institutionId) {
        return courseService.findAllForInstitution(institutionId);
    }

    @GetMapping("/{id}")
    public CourseResponse getById(
            @RequestHeader("X-Institution-Id") Long institutionId,
            @PathVariable Long id
    ) {
        return courseService.findByIdForInstitution(id, institutionId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @RequestHeader("X-Institution-Id") Long institutionId,
            @PathVariable Long id
    ) {
        courseService.deleteForInstitution(id, institutionId);
    }
}
