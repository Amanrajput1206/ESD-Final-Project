package com.academicerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "departments")
@Getter
@Setter
@NoArgsConstructor
public class Department {

    /** Name of the department whose employees may create courses (use case 2.2). */
    public static final String ADMIN = "Admin";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "department_id")
    private Integer departmentId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "capacity")
    private Integer capacity;
}
