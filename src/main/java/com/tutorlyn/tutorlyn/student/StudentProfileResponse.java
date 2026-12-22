package com.tutorlyn.tutorlyn.student;

public record StudentProfileResponse(EducationLevel educationLevel, Byte schoolYear, String institutionName) {

    public static StudentProfileResponse from(Student student){
        return new StudentProfileResponse(student.getEducationLevel(),student.getSchoolYear(),student.getInstitutionName());
    }
}
