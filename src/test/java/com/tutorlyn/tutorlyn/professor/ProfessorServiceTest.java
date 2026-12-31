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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfessorServiceTest {

    @Mock
    private ProfessorRepository professorRepository;
    @InjectMocks
    private ProfessorService professorService;
    private final UUID id = UUID.randomUUID();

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
        when(professorRepository.findById(id)).thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class, () -> professorService.getProfile(id));

        assertEquals(ProfessorError.NOT_FOUND, ex.getError());
    }

    @Test
    void updateProfile_professorNotFound_throwsNotFound() {
        UpdateProfessorProfileRequest profileRequest = new UpdateProfessorProfileRequest(
                "Headline text",
                "Bio text",
                new BigDecimal("20.00"),
                (byte) 1,
                true,
                false,
                false);

        when(professorRepository.findById(id)).thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> professorService.updateProfile(id, profileRequest));

        assertEquals(ProfessorError.NOT_FOUND, ex.getError());

        verify(professorRepository, never()).save(any());
    }

    @Test
    void getProfile_professorExists_returnsProfile() {
        User user = testUser();
        Professor professor = new Professor(user);
        professor.updateProfile(
                "Headline text",
                "Bio text",
                new BigDecimal("20.00"),
                (byte) 1,
                true,
                false,
                true
        );

        when(professorRepository.findById(user.getId())).thenReturn(Optional.of(professor));

        ProfessorProfileResponse profileResponse = professorService.getProfile(user.getId());

        ProfessorProfileResponse expectedResponse = new ProfessorProfileResponse(
                "Headline text",
                "Bio text",
                new BigDecimal("20.00"),
                (byte) 1,
                true,
                false,
                true
        );
        assertEquals(expectedResponse, profileResponse);
    }

    @Test
    void updateProfile_professorExists_updatesProfile() {
        UpdateProfessorProfileRequest profileRequest = new UpdateProfessorProfileRequest(
                "Headline text",
                "Bio text",
                new BigDecimal("20.00"),
                (byte) 1,
                true,
                false,
                true);
        User user = testUser();
        Professor professor = new Professor(user);
        when(professorRepository.findById(user.getId())).thenReturn(Optional.of(professor));

        ProfessorProfileResponse updatedResult = professorService.updateProfile(user.getId(), profileRequest);

        ProfessorProfileResponse expectedResponse = new ProfessorProfileResponse(
                "Headline text",
                "Bio text",
                new BigDecimal("20.00"),
                (byte) 1,
                true,
                false,
                true
        );

        assertEquals(expectedResponse, updatedResult);
        verify(professorRepository, never()).save(any());
    }
}