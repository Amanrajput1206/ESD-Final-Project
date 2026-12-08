package com.academicerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "course_id")
    private Integer courseId;

    @Column(name = "course_code", nullable = false, unique = true, length = 20)
    private String courseCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "year", nullable = false)
    private Integer year;

    /** Stored as VARCHAR (not MySQL ENUM) so it matches create_tables.sql under ddl-auto=validate. */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "term", nullable = false, length = 10)
    private Term term;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "faculty")
    private Employee faculty;

    @Column(name = "credits", nullable = false)
    private Integer credits;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    /** Owned children: saved together with the course (cascade) in one transaction. */
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CourseSchedule> schedules = new ArrayList<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SpecialisationCourse> specialisationCourses = new ArrayList<>();

    /** The prerequisites OF this course (rows where course_prerequisite.course_id = this course). */
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CoursePrerequisite> prerequisites = new ArrayList<>();

    // ---- helpers that keep both sides of each bidirectional association in sync ----

    public void addSchedule(CourseSchedule schedule) {
        schedule.setCourse(this);
        schedules.add(schedule);
    }

    public void addSpecialisation(Specialisation specialisation) {
        SpecialisationCourse link = new SpecialisationCourse();
        link.setSpecialisation(specialisation);
        link.setCourse(this);
        specialisationCourses.add(link);
    }

    public void addPrerequisite(Course prerequisiteCourse, String description) {
        CoursePrerequisite link = new CoursePrerequisite();
        link.setCourse(this);
        link.setPrerequisite(prerequisiteCourse);
        link.setDescription(description);
        prerequisites.add(link);
    }
}
