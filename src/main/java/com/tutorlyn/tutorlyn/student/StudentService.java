package com.tutorlyn.tutorlyn.student;

import com.tutorlyn.tutorlyn.shared.errors.BusinessException;
import com.tutorlyn.tutorlyn.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    private Student findStudent(UUID id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(StudentError.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(UUID id) {
        Student student = findStudent(id);
        return StudentProfileResponse.from(student);
    }

    public Student createProfile(User user) {
        Student student = new Student(user);
        Student savedProfile = studentRepository.save(student);
        return savedProfile;
    }

    @Transactional
    public StudentProfileResponse updateProfile(UUID id, UpdateStudentProfileRequest updateStudentProfile) {
        Student student = findStudent(id);
        student.updateProfile(
                updateStudentProfile.educationLevel(),
                updateStudentProfile.schoolYear(),
                updateStudentProfile.institutionName());
        return StudentProfileResponse.from(student);
    }
}
