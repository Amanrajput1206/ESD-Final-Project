package com.academicerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Self-referencing many-to-many on Course, as a junction entity (it carries an extra
 * column, description, so a plain @ManyToMany would not be enough).
 */
@Entity
@Table(name = "course_prerequisite")
@Getter
@Setter
@NoArgsConstructor
public class CoursePrerequisite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /** The course that HAS the prerequisite. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    /** The course that must be completed first. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prerequisite", nullable = false)
    private Course prerequisite;

    @Column(name = "description")
    private String description;
}
