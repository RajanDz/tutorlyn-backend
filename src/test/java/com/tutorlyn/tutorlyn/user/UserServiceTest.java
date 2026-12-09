package com.tutorlyn.tutorlyn.user;

import com.tutorlyn.tutorlyn.role.Role;
import com.tutorlyn.tutorlyn.role.RoleRepository;
import com.tutorlyn.tutorlyn.role.UserRole;
import com.tutorlyn.tutorlyn.shared.errors.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @InjectMocks
    private UserService userService;


    private User testUser() {
        Set<Role> roles = new HashSet<>();
        return new User("John", "Doe", "JohnDoe44", "test@gmail.com", "John44", "22", LocalDate.of(2000, 1, 1), "DE", "Berlin", "EU", roles);
    }

    private RegistrationRequest validRequest() {
        return new RegistrationRequest("John", "Doe", "JohnDoe44", "johndoe@gmail.com", LocalDate.of(2000, 1, 1), "1234678343", "DE", "EU", "Berlin", "JohnDoe44", UserRole.STUDENT);
    }

    @Test
    void registration_usernameTaken_throwsUsernameAlreadyExists() {
        User existingUser = testUser();
        RegistrationRequest registrationRequest = validRequest();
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
        RegistrationRequest registrationRequest = validRequest();
        when(userRepository.findByUsername(any())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(existingUser));
        BusinessException ex = assertThrows(BusinessException.class, () -> userService.registration(registrationRequest));
        assertEquals(UserError.EMAIL_ALREADY_EXISTS, ex.getError());
        verify(userRepository, never()).save(any());
    }
}