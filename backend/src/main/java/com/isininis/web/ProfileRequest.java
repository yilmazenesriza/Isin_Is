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
        Integer kpssP1,
        Integer kpssP2,
        Integer kpssP3,
        Integer kpssOnlisans,
        Integer kpssOrtaogretim,
        Integer experienceYears,
        String experienceSummary,
        List<String> occupations,
        Integer ydsScore,
        Integer alesScore,
        List<String> licenses,
        List<String> skills,
        List<String> programmingLanguages,
        List<String> keywords,
        Enums.Target target
) {}
