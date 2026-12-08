package com.academicerp.repository;

import com.academicerp.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Integer> {

    boolean existsByCourseCodeIgnoreCase(String courseCode);
}
