package com.tutorlyn.tutorlyn.professor;

import com.tutorlyn.tutorlyn.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfessorService {

    private final ProfessorRepository professorRepository;

    public Professor createProfile(User user) {
        Professor professor = new Professor(user);
        Professor savedProfile = professorRepository.save(professor);
        return savedProfile;
    }
}
