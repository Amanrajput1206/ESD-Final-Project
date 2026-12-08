package com.academicerp.service;

import com.academicerp.dto.FacultyDto;
import com.academicerp.dto.SpecialisationDto;
import com.academicerp.mapper.CourseMapper;
import com.academicerp.repository.EmployeeRepository;
import com.academicerp.repository.SpecialisationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Read-only data that feeds the drop-downs of the Create Course form. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LookupService {

    private final SpecialisationRepository specialisationRepository;
    private final EmployeeRepository employeeRepository;
    private final CourseMapper mapper;

    public List<SpecialisationDto> getSpecialisations() {
        return mapper.toSpecialisationDtos(specialisationRepository.findAll(Sort.by("name")));
    }

    public List<FacultyDto> getFaculty() {
        return employeeRepository.findFaculty().stream().map(mapper::toFacultyDto).toList();
    }
}
