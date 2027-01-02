package com.tutorlyn.tutorlyn.student;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record UpdateStudentProfileRequest(
        @NotNull EducationLevel educationLevel,
        @Schema(types = {"integer"})  @NotNull @Min(1) @Max(9) Byte schoolYear,
        @NotBlank @Size(max = 255) String institutionName
) {
}
