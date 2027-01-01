package com.tutorlyn.tutorlyn.subject;

public record SubjectResponse(Integer id, String name) {

    public static SubjectResponse from(Subject subject){
        return new SubjectResponse(subject.getId(),subject.getName());
    }
}
