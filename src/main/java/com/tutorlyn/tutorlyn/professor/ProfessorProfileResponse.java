package com.tutorlyn.tutorlyn.professor;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProfessorProfileResponse(String headline,
                                       String bio,
                                       BigDecimal hourlyRate,
                                       Byte yearsOfExperience,
                                       Boolean teachesOnline,
                                       Boolean teachesAtHome,
                                       Boolean travelsToStudent) {

    public static ProfessorProfileResponse from(Professor professor){
        return new ProfessorProfileResponse(professor.getHeadline(),
                professor.getBio(),
                professor.getHourlyRate(),
                professor.getYearsOfExperience(),
                professor.isTeachesOnline(),
                professor.isTeachesAtHome(),
                professor.isTravelsToStudent());
    }
}
