package com.tutorlyn.tutorlyn.professor;

import com.tutorlyn.tutorlyn.security.userdetails.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/professors")
@PreAuthorize("hasRole('PROFESSOR')")
@RequiredArgsConstructor
public class ProfessorController {

    private final ProfessorService professorService;

    @GetMapping("/me")
    public ResponseEntity<ProfessorProfileResponse> getProfile(@AuthenticationPrincipal CustomUserDetails principal){
        return ResponseEntity.ok(professorService.getProfile(principal.getId()));
    }

    @PatchMapping("/me")
    public ResponseEntity<ProfessorProfileResponse> updateProfile(@AuthenticationPrincipal CustomUserDetails principal,
                                                                  @Valid @RequestBody UpdateProfessorProfileRequest updateProfessorProfileRequest){
        ProfessorProfileResponse profileResponse = professorService.updateProfile(principal.getId(), updateProfessorProfileRequest);
        return ResponseEntity.ok(profileResponse);
    }
}
