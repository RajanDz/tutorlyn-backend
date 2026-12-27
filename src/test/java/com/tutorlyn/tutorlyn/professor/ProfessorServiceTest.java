package com.tutorlyn.tutorlyn.professor;

import com.tutorlyn.tutorlyn.role.Role;
import com.tutorlyn.tutorlyn.role.UserRole;
import com.tutorlyn.tutorlyn.shared.errors.BusinessException;
import com.tutorlyn.tutorlyn.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

    @Test
    void getProfile_professorNotFound_throwsNotFound() {
        UUID id = UUID.randomUUID();
        when(professorRepository.findById(id)).thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> professorService.getProfile(id));

        assertEquals(ProfessorError.NOT_FOUND, ex.getError());
    }
}