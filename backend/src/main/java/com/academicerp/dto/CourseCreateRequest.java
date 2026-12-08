package com.academicerp.dto;

import com.academicerp.entity.Term;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Body of POST /api/courses. Bean Validation catches malformed input (400) before the
 * service runs; the service then checks the business rules that need the database.
 */
public record CourseCreateRequest(
        @NotBlank(message = "Course code is required")
        @Size(max = 20, message = "Course code must be at most 20 characters")
        @Pattern(regexp = "^\\s*[A-Za-z]{2,4}\\d{3}\\s*$",
                message = "Course code must be 2-4 letters followed by 3 digits, e.g. CS501")
        String courseCode,

        @NotBlank(message = "Course name is required")
        @Size(max = 100, message = "Course name must be at most 100 characters")
        String name,

        @Size(max = 500, message = "Description must be at most 500 characters")
        String description,

        @NotNull(message = "Year is required")
        @Min(value = 2000, message = "Year must be 2000 or later")
        @Max(value = 2100, message = "Year must be 2100 or earlier")
        Integer year,

        @NotNull(message = "Term is required")
        Term term,

        @NotNull(message = "Credits are required")
        @Min(value = 1, message = "Credits must be at least 1")
        @Max(value = 10, message = "Credits must be at most 10")
        Integer credits,

        @NotNull(message = "Capacity is required")
        @Min(value = 1, message = "Capacity must be at least 1")
        @Max(value = 1000, message = "Capacity must be at most 1000")
        Integer capacity,

        /** Optional: the employee teaching the course. */
        Integer facultyId,

        @NotNull(message = "Specialisation is required")
        Integer specialisationId,

        @NotEmpty(message = "At least one schedule slot is required")
        @Size(max = 14, message = "At most 14 schedule slots are allowed")
        List<@NotNull(message = "Schedule slot must not be null") @Valid ScheduleRequest> schedules,

        /** Optional: ids of already existing courses. Null is treated as "no prerequisites". */
        List<@NotNull(message = "Prerequisite id must not be null") Integer> prerequisiteIds
) {
}
