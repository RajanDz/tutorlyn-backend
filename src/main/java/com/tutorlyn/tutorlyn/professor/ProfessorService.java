package com.tutorlyn.tutorlyn.professor;

import com.tutorlyn.tutorlyn.shared.errors.BusinessException;
import com.tutorlyn.tutorlyn.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfessorService {

    private final ProfessorRepository professorRepository;

    private Professor findProfessor(UUID id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ProfessorError.NOT_FOUND));
    }

    public Professor createProfile(User user) {
        Professor professor = new Professor(user);
        Professor savedProfile = professorRepository.save(professor);
        return savedProfile;
    }

    @Transactional(readOnly = true)
    public ProfessorProfileResponse getProfile(UUID id) {
        Professor professor = findProfessor(id);
        return ProfessorProfileResponse.from(professor);
    }

    @Transactional
    public ProfessorProfileResponse updateProfile(UUID id, UpdateProfessorProfileRequest updateProfessorProfileRequest) {
        Professor professor = findProfessor(id);
        professor.updateProfile(updateProfessorProfileRequest.headline(),
                updateProfessorProfileRequest.bio(),
                updateProfessorProfileRequest.hourlyRate(),
                updateProfessorProfileRequest.yearsOfExperience(),
                updateProfessorProfileRequest.teachesOnline(),
                updateProfessorProfileRequest.teachesAtHome(),
                updateProfessorProfileRequest.travelsToStudent());
        return ProfessorProfileResponse.from(professor);
    }
}
