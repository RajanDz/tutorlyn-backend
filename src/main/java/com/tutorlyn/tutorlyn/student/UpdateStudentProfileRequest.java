package com.tutorlyn.tutorlyn.student;

import jakarta.validation.constraints.*;

public record UpdateStudentProfileRequest(
        @NotNull EducationLevel educationLevel,
        @NotNull @Min(1) @Max(9) Byte schoolYear,
        @NotBlank @Size(max = 255) String institutionName
) {
}
