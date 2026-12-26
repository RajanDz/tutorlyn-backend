package com.tutorlyn.tutorlyn.professor;

import com.tutorlyn.tutorlyn.shared.errors.BusinessException;
import com.tutorlyn.tutorlyn.shared.errors.ErrorType;
import com.tutorlyn.tutorlyn.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfessorService {

    private final ProfessorRepository professorRepository;

    public Professor createProfile(User user) {
        Professor professor = new Professor(user);
        Professor savedProfile = professorRepository.save(professor);
        return savedProfile;
    }

    public ProfessorProfileResponse getProfile(UUID id){
        Professor professor = professorRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ProfessorError.NOT_FOUND));
        return new ProfessorProfileResponse(professor.getHeadline(),
                professor.getBio(),
                professor.getHourlyRate(),
                professor.getYearsOfExperience(),
                professor.isTeachesOnline(),
                professor.isTeachesAtHome(),
                professor.isTravelsToStudent());
    }

    @Transactional
    public ProfessorProfileResponse updateProfile(UUID id, UpdateProfessorProfileRequest updateProfessorProfileRequest){
        Professor professor = professorRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ProfessorError.NOT_FOUND));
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
