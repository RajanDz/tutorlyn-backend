package com.tutorlyn.tutorlyn.user;

import com.tutorlyn.tutorlyn.professor.ProfessorService;
import com.tutorlyn.tutorlyn.role.Role;
import com.tutorlyn.tutorlyn.role.RoleError;
import com.tutorlyn.tutorlyn.role.RoleRepository;
import com.tutorlyn.tutorlyn.shared.errors.BusinessException;
import com.tutorlyn.tutorlyn.student.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProfessorService professorService;
    private final StudentService studentService;


    @Transactional
    public UserResponse registration(RegistrationRequest registrationRequest) {
        if (userRepository.findByUsername(registrationRequest.username()).isPresent()) {
            throw new BusinessException(UserError.USERNAME_ALREADY_EXISTS, registrationRequest.username());
        }
        if (userRepository.findByEmail(registrationRequest.email()).isPresent()) {
            throw new BusinessException(UserError.EMAIL_ALREADY_EXISTS, registrationRequest.email());
        }

        Role role = roleRepository.findByName(registrationRequest.role().toString())
                .orElseThrow(() -> new BusinessException(RoleError.NOT_FOUND, registrationRequest.role()));

        Set<Role> roles = new HashSet<>(Set.of(role));

        User user = User.createUser(
                registrationRequest.firstname(),
                registrationRequest.lastname(),
                registrationRequest.username(),
                registrationRequest.email(),
                passwordEncoder.encode(registrationRequest.password()),
                registrationRequest.phoneNumber(),
                registrationRequest.dateOfBirth(),
                registrationRequest.countryCode(),
                registrationRequest.city(),
                registrationRequest.timezone(),
                roles);

        User savedUser = userRepository.save(user);

        switch (registrationRequest.role()) {
            case STUDENT -> studentService.createProfile(savedUser);
            case PROFESSOR -> professorService.createProfile(savedUser);
            default ->
                    throw new IllegalStateException("No profile defined for this role " + registrationRequest.role());
        }

        return new UserResponse(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail());
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new BusinessException(UserError.NOT_FOUND_BY_USERNAME, username));
    }
}
