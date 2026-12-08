package com.academicerp.repository;

import com.academicerp.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    /** Used at login to map a Google email to an employee (and hence a role). */
    @Query("select e from Employee e join fetch e.department where lower(e.email) = lower(:email)")
    Optional<Employee> findByEmailWithDepartment(@Param("email") String email);

    /** Employees who can teach: everyone outside the Admin department. */
    @Query("select e from Employee e join fetch e.department d "
            + "where d.name <> 'Admin' order by e.firstName, e.lastName")
    List<Employee> findFaculty();
}
