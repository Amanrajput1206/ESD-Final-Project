-- =====================================================================
-- Academic ERP - Use Case 2.2 Course Creation
-- create_tables.sql : tables with PK / NOT NULL / UNIQUE / CHECK only.
-- All foreign keys are added later in alter_tables.sql.
-- Run order: create_tables.sql -> alter_tables.sql -> insert_data.sql
-- =====================================================================

DROP DATABASE IF EXISTS academic_erp;
CREATE DATABASE academic_erp CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE academic_erp;

-- ---------------------------------------------------------------------
-- departments : used to decide whether an employee belongs to "Admin"
-- ---------------------------------------------------------------------
CREATE TABLE departments (
    department_id INT          NOT NULL AUTO_INCREMENT,
    name          VARCHAR(100) NOT NULL,
    capacity      INT          NULL,
    CONSTRAINT pk_departments PRIMARY KEY (department_id),
    CONSTRAINT uq_departments_name UNIQUE (name),
    CONSTRAINT ck_departments_capacity CHECK (capacity IS NULL OR capacity >= 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- employees : login identity (Google email) and faculty for courses
-- ---------------------------------------------------------------------
CREATE TABLE employees (
    employee_id     INT          NOT NULL AUTO_INCREMENT,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NULL,
    email           VARCHAR(255) NOT NULL,
    title           VARCHAR(100) NULL,
    photograph_path VARCHAR(255) NULL,
    department      INT          NOT NULL,
    CONSTRAINT pk_employees PRIMARY KEY (employee_id),
    CONSTRAINT uq_employees_email UNIQUE (email)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- specialisation : source of the specialisation drop-down
-- ---------------------------------------------------------------------
CREATE TABLE specialisation (
    specialisation_id INT          NOT NULL AUTO_INCREMENT,
    code              VARCHAR(20)  NOT NULL,
    name              VARCHAR(100) NOT NULL,
    description       VARCHAR(500) NULL,
    year              INT          NULL,
    credits_required  INT          NULL,
    CONSTRAINT pk_specialisation PRIMARY KEY (specialisation_id),
    CONSTRAINT uq_specialisation_code UNIQUE (code),
    CONSTRAINT ck_specialisation_credits CHECK (credits_required IS NULL OR credits_required > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- courses : the main entity created by use case 2.2
-- ---------------------------------------------------------------------
CREATE TABLE courses (
    course_id   INT          NOT NULL AUTO_INCREMENT,
    course_code VARCHAR(20)  NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500) NULL,
    year        INT          NOT NULL,
    term        VARCHAR(10)  NOT NULL,
    faculty     INT          NULL,
    credits     INT          NOT NULL,
    capacity    INT          NOT NULL,
    CONSTRAINT pk_courses PRIMARY KEY (course_id),
    CONSTRAINT uq_courses_code UNIQUE (course_code),
    CONSTRAINT ck_courses_credits  CHECK (credits BETWEEN 1 AND 10),
    CONSTRAINT ck_courses_capacity CHECK (capacity BETWEEN 1 AND 1000),
    CONSTRAINT ck_courses_year     CHECK (year BETWEEN 2000 AND 2100),
    CONSTRAINT ck_courses_term     CHECK (term IN ('SPRING', 'SUMMER', 'FALL'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- course_schedule : one course has 1..n weekly slots
-- ---------------------------------------------------------------------
CREATE TABLE course_schedule (
    id        INT         NOT NULL AUTO_INCREMENT,
    course_id INT         NOT NULL,
    time      TIME        NOT NULL,
    day       VARCHAR(10) NOT NULL,
    room      VARCHAR(20) NOT NULL,
    building  VARCHAR(50) NOT NULL,
    CONSTRAINT pk_course_schedule PRIMARY KEY (id),
    CONSTRAINT uq_course_schedule_slot UNIQUE (course_id, day, time),
    CONSTRAINT ck_course_schedule_day CHECK (day IN ('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY',
                                                    'FRIDAY', 'SATURDAY', 'SUNDAY'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- specialisation_course : junction between specialisation and courses
-- ---------------------------------------------------------------------
CREATE TABLE specialisation_course (
    id                INT NOT NULL AUTO_INCREMENT,
    specialisation_id INT NOT NULL,
    course_id         INT NOT NULL,
    CONSTRAINT pk_specialisation_course PRIMARY KEY (id),
    CONSTRAINT uq_specialisation_course UNIQUE (specialisation_id, course_id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- course_prerequisite : self-referencing many-to-many on courses
-- (course_id <> prerequisite cannot be a CHECK: MySQL does not allow a CHECK
--  on a column used by an FK referential action, error 3823. Through the API
--  a new course has no id until it is saved, so it cannot list itself.)
-- ---------------------------------------------------------------------
CREATE TABLE course_prerequisite (
    id           INT          NOT NULL AUTO_INCREMENT,
    course_id    INT          NOT NULL,
    prerequisite INT          NOT NULL,
    description  VARCHAR(255) NULL,
    CONSTRAINT pk_course_prerequisite PRIMARY KEY (id),
    CONSTRAINT uq_course_prerequisite UNIQUE (course_id, prerequisite)
) ENGINE = InnoDB;
