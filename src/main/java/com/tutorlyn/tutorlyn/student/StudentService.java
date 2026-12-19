package com.tutorlyn.tutorlyn.student;

import com.tutorlyn.tutorlyn.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    public Student createProfile(User user) {
        Student student = new Student(user);
        Student savedProfile = studentRepository.save(student);
        return savedProfile;
    }
}
