package com.isininis.web;

import com.isininis.domain.Enums;

import java.time.LocalDate;
import java.util.List;

public record ProfileRequest(
        String fullName,
        LocalDate birthDate,
        Enums.Gender gender,
        String city,
        List<String> preferredCities,
        Enums.EducationLevel educationLevel,
        String department,
        String university,
        Integer graduationYear,
        Double kpssP1,
        Double kpssP2,
        Double kpssP3,
        Double kpssOnlisans,
        Double kpssOrtaogretim,
        Integer experienceYears,
        String experienceSummary,
        List<String> occupations,
        List<String> osymNitelikCodes,
        Double ydsScore,
        Double alesScore,
        List<String> licenses,
        List<String> skills,
        List<String> programmingLanguages,
        List<String> keywords,
        Enums.Target target,
        Boolean disabilityReport
) {}
