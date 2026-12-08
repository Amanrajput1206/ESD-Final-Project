-- =====================================================================
-- Academic ERP - Use Case 2.2 Course Creation
-- alter_tables.sql : all foreign keys, added after every table exists.
-- =====================================================================

USE academic_erp;

-- An employee belongs to one department. A department in use cannot be deleted.
ALTER TABLE employees
    ADD CONSTRAINT fk_employees_department
        FOREIGN KEY (department) REFERENCES departments (department_id)
        ON DELETE RESTRICT ON UPDATE CASCADE;

-- Faculty is optional. If the employee leaves, the course stays but loses its faculty.
ALTER TABLE courses
    ADD CONSTRAINT fk_courses_faculty
        FOREIGN KEY (faculty) REFERENCES employees (employee_id)
        ON DELETE SET NULL ON UPDATE CASCADE;

-- Schedule slots are owned by the course: delete the course, delete its slots.
ALTER TABLE course_schedule
    ADD CONSTRAINT fk_course_schedule_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON DELETE CASCADE ON UPDATE CASCADE;

-- Link rows disappear with either side.
ALTER TABLE specialisation_course
    ADD CONSTRAINT fk_spec_course_specialisation
        FOREIGN KEY (specialisation_id) REFERENCES specialisation (specialisation_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    ADD CONSTRAINT fk_spec_course_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON DELETE CASCADE ON UPDATE CASCADE;

-- Deleting a course removes ITS prerequisite list (CASCADE on course_id),
-- but a course that is still a prerequisite of another cannot be deleted (RESTRICT).
ALTER TABLE course_prerequisite
    ADD CONSTRAINT fk_course_prereq_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    ADD CONSTRAINT fk_course_prereq_prerequisite
        FOREIGN KEY (prerequisite) REFERENCES courses (course_id)
        ON DELETE RESTRICT ON UPDATE CASCADE;

-- Indexes for lookups not already covered by a UNIQUE key's leftmost column.
CREATE INDEX idx_specialisation_course_course ON specialisation_course (course_id);
CREATE INDEX idx_course_prerequisite_prereq ON course_prerequisite (prerequisite);
