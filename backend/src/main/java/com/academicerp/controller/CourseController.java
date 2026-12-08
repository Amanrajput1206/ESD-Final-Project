package com.academicerp.controller;

import com.academicerp.dto.CourseCreateRequest;
import com.academicerp.dto.CourseResponse;
import com.academicerp.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
/** All endpoints need a signed-in user (ADMIN or USER); creating a course needs ADMIN. */
public class CourseController {

    private final CourseService courseService;

    /** Use case 2.2: create a course. Returns 201 Created with a Location header. */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CourseCreateRequest request) {
        CourseResponse created = courseService.createCourse(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** Course catalogue; also the source for the prerequisite picker. */
    @GetMapping
    public List<CourseResponse> getAllCourses() {
        return courseService.getAllCourses();
    }

    @GetMapping("/{id}")
    public CourseResponse getCourse(@PathVariable Integer id) {
        return courseService.getCourse(id);
    }
}
