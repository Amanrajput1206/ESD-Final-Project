-- =====================================================================
-- Academic ERP - Use Case 2.2 Course Creation
-- insert_data.sql : seed data (departments, employees, specialisations,
-- and a few existing courses so that prerequisites can be selected).
--
-- IMPORTANT: the email of the Admin-department employee below must be the
-- Google account used for the ADMIN demo. The Normal User's Google account
-- must NOT be in employees under the Admin department.
-- =====================================================================

USE academic_erp;

INSERT INTO departments (department_id, name, capacity) VALUES
    (1, 'Admin',            20),
    (2, 'Computer Science', 60),
    (3, 'Electronics',      40),
    (4, 'Accounts',         10);

INSERT INTO employees (employee_id, first_name, last_name, email, title, photograph_path, department) VALUES
    (1, 'Aman',   'Rajput', 'itsrajputaman1206@gmail.com', 'Academic Administrator', NULL, 1),
    (2, 'Ravi',   'Kumar',  'ravi.kumar@iiitb.example',   'Professor',           NULL, 2),
    (3, 'Priya',  'Sharma', 'priya.sharma@iiitb.example', 'Associate Professor', NULL, 2),
    (4, 'Suresh', 'Iyer',   'suresh.iyer@iiitb.example',  'Assistant Professor', NULL, 3);

INSERT INTO specialisation (specialisation_id, code, name, description, year, credits_required) VALUES
    (1, 'TSCD', 'Theory and Systems in Computer Design', 'Algorithms, systems and computer architecture', 2026, 24),
    (2, 'DS',   'Data Sciences',                         'Machine learning, statistics and data systems', 2026, 24),
    (3, 'NC',   'Networking and Communication',          'Computer networks and wireless communication', 2026, 24),
    (4, 'VLSI', 'VLSI Systems',                          'Digital and analog VLSI design',               2026, 24),
    (5, 'SE',   'Software Engineering',                  'Enterprise software design and development',   2026, 24);

INSERT INTO courses (course_id, course_code, name, description, year, term, faculty, credits, capacity) VALUES
    (1, 'CS501', 'Programming Fundamentals', 'Problem solving with C and Python',          2026, 'FALL',   2, 4, 120),
    (2, 'CS502', 'Data Structures',          'Lists, trees, graphs and hashing',           2026, 'FALL',   3, 4, 100),
    (3, 'CS511', 'Design of Algorithms',     'Greedy, divide and conquer, DP, NP-hardness', 2026, 'SPRING', 2, 4, 80),
    (4, 'CS512', 'Database Systems',         'Relational model, SQL, transactions',        2026, 'SPRING', 3, 4, 90),
    (5, 'EC501', 'Digital Design',           'Combinational and sequential circuits',      2026, 'FALL',   4, 3, 60);

INSERT INTO course_schedule (course_id, time, day, room, building) VALUES
    (1, '09:00:00', 'MONDAY',    'R101', 'Ramanujan Block'),
    (1, '09:00:00', 'WEDNESDAY', 'R101', 'Ramanujan Block'),
    (2, '11:00:00', 'TUESDAY',   'R102', 'Ramanujan Block'),
    (2, '11:00:00', 'THURSDAY',  'R102', 'Ramanujan Block'),
    (3, '14:00:00', 'MONDAY',    'A201', 'Aryabhata Block'),
    (4, '10:00:00', 'FRIDAY',    'A202', 'Aryabhata Block'),
    (5, '15:30:00', 'WEDNESDAY', 'L01',  'Lab Complex');

INSERT INTO specialisation_course (specialisation_id, course_id) VALUES
    (5, 1),
    (1, 2),
    (1, 3),
    (2, 4),
    (4, 5);

INSERT INTO course_prerequisite (course_id, prerequisite, description) VALUES
    (2, 1, 'Basic programming is required'),
    (3, 2, 'Familiarity with standard data structures'),
    (4, 2, 'Data structures used for indexing');
