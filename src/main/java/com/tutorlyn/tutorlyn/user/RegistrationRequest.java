package com.tutorlyn.tutorlyn.user;

import com.tutorlyn.tutorlyn.role.UserRole;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;

public record RegistrationRequest(
        @NotBlank @Size(max = 100) String firstname
        ,@NotBlank @Size(max = 100) String lastname
        ,@NotBlank @Size(max = 50) String username
        ,@NotBlank @Email String email
        ,@NotNull @Past LocalDate dateOfBirth
        ,@NotBlank @Size(max = 20) String phoneNumber
        ,@NotBlank @Size(min = 2,max = 2) String countryCode,
        @NotBlank @Size(max = 50) String timezone
        ,@NotBlank @Size(max = 100) String city
        ,@NotBlank @Size(min = 8,max = 72)
        @Pattern(regexp = ".*[!@#$%^&*()_+=-].*", message = "Password needs to contain minimum one special character")
        String password
        ,@NotNull UserRole role
        ) {
}
