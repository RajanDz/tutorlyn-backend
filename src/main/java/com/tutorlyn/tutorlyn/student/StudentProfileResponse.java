package com.tutorlyn.tutorlyn.student;

import io.swagger.v3.oas.annotations.media.Schema;

public record StudentProfileResponse(EducationLevel educationLevel, @Schema(types = {"integer"}) Byte schoolYear, String institutionName) {

    public static StudentProfileResponse from(Student student){
        return new StudentProfileResponse(student.getEducationLevel(),student.getSchoolYear(),student.getInstitutionName());
    }
}
