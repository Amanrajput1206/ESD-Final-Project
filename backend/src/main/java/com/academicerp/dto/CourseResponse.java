package com.academicerp.dto;

import com.academicerp.entity.Term;

import java.util.List;

public record CourseResponse(
        Integer id,
        String courseCode,
        String name,
        String description,
        Integer year,
        Term term,
        Integer credits,
        Integer capacity,
        FacultyDto faculty,
        List<SpecialisationDto> specialisations,
        List<ScheduleResponse> schedules,
        List<CourseSummaryDto> prerequisites
) {
}
