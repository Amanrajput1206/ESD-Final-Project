package com.academicerp.dto;

/** Small view of a course, used for prerequisite lists and the prerequisite picker. */
public record CourseSummaryDto(Integer id, String courseCode, String name) {
}
