package com.tutorlyn.tutorlyn.professor;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record ProfessorProfileResponse(String headline,
                                       String bio,
                                       BigDecimal hourlyRate,
                                       @Schema(types = {"integer"}) Byte yearsOfExperience,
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
