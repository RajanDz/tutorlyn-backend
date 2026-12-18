package com.tutorlyn.tutorlyn.student;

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

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;


    private User testUser() {
        Role role = new Role(UserRole.STUDENT.toString());
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        return new User("John", "Doe", "JohnDoe44", "test@gmail.com", "John44", "22", LocalDate.of(2000, 1, 1), "DE", "Berlin", "EU", roles);
    }

    @Test
    void createProfile_savesStudentForGivenUser() {
        User user = testUser();
        studentService.createProfile(user);
        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).save(captor.capture());
        Student student = captor.getValue();
        assertSame(user, student.getUser());
    }

}