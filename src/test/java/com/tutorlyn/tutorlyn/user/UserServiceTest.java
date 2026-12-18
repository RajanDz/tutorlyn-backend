package com.tutorlyn.tutorlyn.user;

import com.tutorlyn.tutorlyn.professor.ProfessorService;
import com.tutorlyn.tutorlyn.role.Role;
import com.tutorlyn.tutorlyn.role.RoleError;
import com.tutorlyn.tutorlyn.role.RoleRepository;
import com.tutorlyn.tutorlyn.role.UserRole;
import com.tutorlyn.tutorlyn.shared.errors.BusinessException;
import com.tutorlyn.tutorlyn.student.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private StudentService studentService;

    @Mock
    private ProfessorService professorService;

    @InjectMocks
    private UserService userService;


    private User testUser() {
        Set<Role> roles = new HashSet<>();
        return new User("John", "Doe", "JohnDoe44", "test@gmail.com", "John44", "22", LocalDate.of(2000, 1, 1), "DE", "Berlin", "EU", roles);
    }

    private RegistrationRequest validRequest(UserRole userRole) {
        return new RegistrationRequest("John", "Doe", "JohnDoe44", "johndoe@gmail.com", LocalDate.of(2000, 1, 1), "1234678343", "DE", "EU", "Berlin", "JohnDoe44", userRole);
    }

    @Test
    void registration_usernameTaken_throwsUsernameAlreadyExists() {
        User existingUser = testUser();
        RegistrationRequest registrationRequest = validRequest(UserRole.STUDENT);
        when(userRepository.findByUsername(any())).thenReturn(Optional.of(existingUser));
        BusinessException ex = assertThrows(BusinessException.class, () -> {
            userService.registration(registrationRequest);
        });
        assertEquals(UserError.USERNAME_ALREADY_EXISTS, ex.getError());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registration_emailTaken_throwsEmailAlreadyExists() {
        User existingUser = testUser();
        RegistrationRequest registrationRequest = validRequest(UserRole.STUDENT);
        when(userRepository.findByUsername(any())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(existingUser));
        BusinessException ex = assertThrows(BusinessException.class, () -> userService.registration(registrationRequest));
        assertEquals(UserError.EMAIL_ALREADY_EXISTS, ex.getError());
        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(UserRole.class)
    void registration_validRequest_savesUserWithHashedPassword(UserRole userRole) {
        RegistrationRequest req = validRequest(userRole);
        when(userRepository.findByUsername(any())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Role role = new Role(userRole.toString());
        when(roleRepository.findByName(userRole.toString())).thenReturn(Optional.of(role));
        when(passwordEncoder.encode(any())).thenReturn("hashed-password");
        userService.registration(req);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User savedUser = captor.getValue();
        assertEquals("hashed-password", savedUser.getPassword());
        assertEquals(req.username(), savedUser.getUsername());
        assertTrue(savedUser.getRoles().contains(role));
        verify(passwordEncoder).encode(req.password());
    }


    @Test
    void registration_studentRole_createsStudentProfile() {
        UserRole studentRole = UserRole.STUDENT;
        Role role = new Role(studentRole.toString());
        RegistrationRequest req = validRequest(studentRole);
        when(userRepository.findByUsername(any())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(roleRepository.findByName(studentRole.toString())).thenReturn(Optional.of(role));
        when(passwordEncoder.encode(any())).thenReturn("hashed-password");
        userService.registration(req);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User savedUser = captor.getValue();
        verify(studentService).createProfile(savedUser);
        verify(professorService, never()).createProfile(any());
    }

    @Test
    void registration_professorRole_createsProfessorProfile() {
        UserRole professorRole = UserRole.PROFESSOR;
        Role role = new Role(professorRole.toString());
        RegistrationRequest req = validRequest(professorRole);
        when(userRepository.findByUsername(any())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(roleRepository.findByName(professorRole.toString())).thenReturn(Optional.of(role));
        when(passwordEncoder.encode(any())).thenReturn("hashed-password");
        userService.registration(req);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User savedUser = captor.getValue();
        verify(professorService).createProfile(savedUser);
        verify(studentService, never()).createProfile(any());
    }

    @Test
    void registration_roleNotFound_throwsNotFound() {
        RegistrationRequest req = validRequest(UserRole.STUDENT);
        when(userRepository.findByUsername(any())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(roleRepository.findByName(any())).thenReturn(Optional.empty());
        BusinessException ex = assertThrows(BusinessException.class, () -> userService.registration(req));
        assertEquals(RoleError.NOT_FOUND, ex.getError());
        verify(userRepository, never()).save(any());
    }
}