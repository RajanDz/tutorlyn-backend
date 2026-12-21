package com.tutorlyn.tutorlyn.student;

import java.time.Instant;

public record StudentProfileResponse(EducationLevel educationLevel, Byte schoolYear, String institutionName) {
}
