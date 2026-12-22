package com.tutorlyn.tutorlyn.student;

import com.tutorlyn.tutorlyn.security.userdetails.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/students")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/me")
    public ResponseEntity<StudentProfileResponse> getProfile(@AuthenticationPrincipal CustomUserDetails principal){
        StudentProfileResponse profileResponse = studentService.getProfile(principal.getId());
        return ResponseEntity.ok(profileResponse);
    }

    @PatchMapping("/me")
    public ResponseEntity<StudentProfileResponse> updateProfile(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody @Valid UpdateStudentProfileRequest studentProfileRequest
    ) {
        StudentProfileResponse profileResponse = studentService.updateProfile(principal.getId(), studentProfileRequest);
        return ResponseEntity.ok(profileResponse);
    }
}
