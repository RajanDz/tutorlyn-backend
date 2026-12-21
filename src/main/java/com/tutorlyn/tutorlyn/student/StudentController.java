package com.tutorlyn.tutorlyn.student;

import com.tutorlyn.tutorlyn.security.userdetails.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @PatchMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentProfileResponse> updateProfile(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody @Valid UpdateStudentProfileRequest studentProfileRequest
    ) {
        StudentProfileResponse profileResponse = studentService.updateProfile(principal.getId(), studentProfileRequest);
        return ResponseEntity.ok(profileResponse);
    }
}
