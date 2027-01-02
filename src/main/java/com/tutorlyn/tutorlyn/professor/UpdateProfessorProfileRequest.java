package com.tutorlyn.tutorlyn.professor;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateProfessorProfileRequest(
        @NotBlank @Size(max = 100) String headline,
        @NotBlank @Size(max = 2000) String bio,
        @NotNull @DecimalMin(value = "0", inclusive = false) @Digits(integer = 8, fraction = 2) BigDecimal hourlyRate,
        @Schema(types = {"integer"}) @NotNull @Min(0) @Max(60) Byte yearsOfExperience,
        @NotNull Boolean teachesOnline,
        @NotNull Boolean teachesAtHome,
        @NotNull Boolean travelsToStudent
) {

    @AssertTrue(message = "One of the ways to hold classes must be set")
    @Schema(hidden = true)
    public boolean isTeachingModeSelected() {
        return Boolean.TRUE.equals(teachesOnline)
                || Boolean.TRUE.equals(teachesAtHome)
                || Boolean.TRUE.equals(travelsToStudent);
    }
}
