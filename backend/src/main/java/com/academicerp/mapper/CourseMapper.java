package com.academicerp.mapper;

import com.academicerp.dto.*;
import com.academicerp.entity.*;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/** Entity -> DTO conversion. Kept in one place so the API shape is easy to change. */
@Component
public class CourseMapper {

    public CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getCourseId(),
                course.getCourseCode(),
                course.getName(),
                course.getDescription(),
                course.getYear(),
                course.getTerm(),
                course.getCredits(),
                course.getCapacity(),
                course.getFaculty() == null ? null : toFacultyDto(course.getFaculty()),
                course.getSpecialisationCourses().stream()
                        .map(link -> toSpecialisationDto(link.getSpecialisation()))
                        .toList(),
                course.getSchedules().stream()
                        .sorted(Comparator.comparing(CourseSchedule::getDay)
                                .thenComparing(CourseSchedule::getTime))
                        .map(this::toScheduleResponse)
                        .toList(),
                course.getPrerequisites().stream()
                        .map(link -> toSummary(link.getPrerequisite()))
                        .sorted(Comparator.comparing(CourseSummaryDto::courseCode))
                        .toList()
        );
    }

    public CourseSummaryDto toSummary(Course course) {
        return new CourseSummaryDto(course.getCourseId(), course.getCourseCode(), course.getName());
    }

    public ScheduleResponse toScheduleResponse(CourseSchedule s) {
        return new ScheduleResponse(s.getId(), s.getDay(), s.getTime(), s.getRoom(), s.getBuilding());
    }

    public SpecialisationDto toSpecialisationDto(Specialisation s) {
        return new SpecialisationDto(s.getSpecialisationId(), s.getCode(), s.getName(), s.getDescription());
    }

    public FacultyDto toFacultyDto(Employee e) {
        return new FacultyDto(e.getEmployeeId(), e.getFullName(), e.getTitle(), e.getDepartment().getName());
    }

    public List<SpecialisationDto> toSpecialisationDtos(List<Specialisation> list) {
        return list.stream().map(this::toSpecialisationDto).toList();
    }
}
