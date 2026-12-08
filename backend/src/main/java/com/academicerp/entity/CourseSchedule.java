package com.academicerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Entity
@Table(name = "course_schedule")
@Getter
@Setter
@NoArgsConstructor
public class CourseSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    /** Start time of the slot. */
    @Column(name = "time", nullable = false)
    private LocalTime time;

    /** java.time.DayOfWeek names (MONDAY..SUNDAY) match the CHECK constraint ck_course_schedule_day. */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "day", nullable = false, length = 10)
    private DayOfWeek day;

    @Column(name = "room", nullable = false, length = 20)
    private String room;

    @Column(name = "building", nullable = false, length = 50)
    private String building;
}
