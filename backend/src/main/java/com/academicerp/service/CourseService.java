package com.academicerp.service;

import com.academicerp.dto.CourseCreateRequest;
import com.academicerp.dto.CourseResponse;
import com.academicerp.dto.ScheduleRequest;
import com.academicerp.entity.*;
import com.academicerp.exception.BusinessValidationException;
import com.academicerp.exception.DuplicateResourceException;
import com.academicerp.exception.ResourceNotFoundException;
import com.academicerp.mapper.CourseMapper;
import com.academicerp.repository.CourseRepository;
import com.academicerp.repository.EmployeeRepository;
import com.academicerp.repository.SpecialisationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final SpecialisationRepository specialisationRepository;
    private final EmployeeRepository employeeRepository;
    private final CourseMapper courseMapper;

    /**
     * Use case 2.2. Everything (course, schedule slots, specialisation link, prerequisite rows)
     * is saved in ONE transaction: if any step fails, nothing is written.
     */
    @Transactional
    public CourseResponse createCourse(CourseCreateRequest request) {
        String code = request.courseCode().trim().toUpperCase(Locale.ROOT);

        // 1. Course code must be unique (case-insensitive). The DB UNIQUE key is the backstop.
        if (courseRepository.existsByCourseCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("A course with code " + code + " already exists");
        }

        // 2. Specialisation must exist (it comes from the drop-down, but the API can be called directly).
        Specialisation specialisation = specialisationRepository.findById(request.specialisationId())
                .orElseThrow(() -> new BusinessValidationException("specialisationId",
                        "Specialisation with id " + request.specialisationId() + " does not exist"));

        // 3. Faculty is optional, but if given it must be an existing non-admin employee.
        Employee faculty = null;
        if (request.facultyId() != null) {
            faculty = employeeRepository.findById(request.facultyId())
                    .orElseThrow(() -> new BusinessValidationException("facultyId",
                            "Faculty with id " + request.facultyId() + " does not exist"));
            if (Department.ADMIN.equalsIgnoreCase(faculty.getDepartment().getName())) {
                throw new BusinessValidationException("facultyId",
                        "Employee " + faculty.getFullName() + " is in the Admin department and cannot teach a course");
            }
        }

        // 4. No two slots of this course at the same day + time.
        validateSchedules(request.schedules());

        // 5. Prerequisites must be distinct, already existing courses.
        List<Course> prerequisites = loadPrerequisites(request.prerequisiteIds());

        Course course = new Course();
        course.setCourseCode(code);
        course.setName(request.name().trim());
        course.setDescription(blankToNull(request.description()));
        course.setYear(request.year());
        course.setTerm(request.term());
        course.setCredits(request.credits());
        course.setCapacity(request.capacity());
        course.setFaculty(faculty);

        for (ScheduleRequest s : request.schedules()) {
            CourseSchedule slot = new CourseSchedule();
            slot.setDay(s.day());
            slot.setTime(s.time().withSecond(0).withNano(0));
            slot.setRoom(s.room().trim().toUpperCase(Locale.ROOT));
            slot.setBuilding(s.building().trim());
            course.addSchedule(slot);
        }
        course.addSpecialisation(specialisation);
        prerequisites.forEach(p -> course.addPrerequisite(p, null));

        // Cascade saves the children too. saveAndFlush makes DB errors surface here, inside the transaction.
        Course saved = courseRepository.saveAndFlush(course);
        return courseMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll(Sort.by("courseCode")).stream()
                .map(courseMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse getCourse(Integer id) {
        return courseRepository.findById(id)
                .map(courseMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Course with id " + id + " not found"));
    }

    // ------------------------------------------------------------------------------------

    private void validateSchedules(List<ScheduleRequest> schedules) {
        Set<String> seen = new HashSet<>();
        for (ScheduleRequest s : schedules) {
            String key = s.day() + " " + s.time().withSecond(0).withNano(0);
            if (!seen.add(key)) {
                throw new BusinessValidationException("schedules",
                        "Two schedule slots clash: " + key + " appears more than once");
            }
        }
    }

    private List<Course> loadPrerequisites(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        Set<Integer> distinct = new LinkedHashSet<>(ids);
        if (distinct.size() != ids.size()) {
            throw new BusinessValidationException("prerequisiteIds", "The same prerequisite is selected more than once");
        }
        List<Course> found = courseRepository.findAllById(distinct);
        if (found.size() != distinct.size()) {
            Set<Integer> foundIds = found.stream().map(Course::getCourseId).collect(Collectors.toSet());
            List<Integer> missing = distinct.stream().filter(id -> !foundIds.contains(id)).toList();
            throw new BusinessValidationException("prerequisiteIds",
                    "Prerequisite course(s) with id " + missing + " do not exist");
        }
        return found;
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
