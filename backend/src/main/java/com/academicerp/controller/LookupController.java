package com.academicerp.controller;

import com.academicerp.dto.FacultyDto;
import com.academicerp.dto.SpecialisationDto;
import com.academicerp.service.LookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LookupController {

    private final LookupService lookupService;

    /** Specialisation drop-down. */
    @GetMapping("/specialisations")
    public List<SpecialisationDto> getSpecialisations() {
        return lookupService.getSpecialisations();
    }

    /** Optional faculty drop-down. */
    @GetMapping("/employees/faculty")
    @PreAuthorize("hasRole('ADMIN')")
    public List<FacultyDto> getFaculty() {
        return lookupService.getFaculty();
    }
}
