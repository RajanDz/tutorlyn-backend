package com.tutorlyn.tutorlyn.professor;

import com.tutorlyn.tutorlyn.role.Role;
import com.tutorlyn.tutorlyn.role.UserRole;
import com.tutorlyn.tutorlyn.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
class ProfessorServiceTest {

    @Mock
    private ProfessorRepository professorRepository;

    @InjectMocks
    private ProfessorService professorService;

    private User testUser() {
        Role role = new Role(UserRole.PROFESSOR.toString());
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        return new User("John", "Doe", "JohnDoe44", "test@gmail.com", "John44", "22", LocalDate.of(2000, 1, 1), "DE", "Berlin", "EU", roles);
    }

    @Test
    void createProfile_savesProfessorForGivenUser() {
        User user = testUser();
        professorService.createProfile(user);
        ArgumentCaptor<Professor> captor = ArgumentCaptor.forClass(Professor.class);
        verify(professorRepository).save(captor.capture());
        Professor professor = captor.getValue();
        assertSame(user, professor.getUser());
        assertFalse(professor.isTeachesAtHome());
        assertFalse(professor.isTeachesOnline());
        assertFalse(professor.isTravelsToStudent());
    }

}