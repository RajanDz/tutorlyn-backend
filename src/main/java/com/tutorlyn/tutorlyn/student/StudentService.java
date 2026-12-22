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

    public Student createProfile(User user) {
        Student student = new Student(user);
        Student savedProfile = studentRepository.save(student);
        return savedProfile;
    }

    @Transactional
    public StudentProfileResponse updateProfile(UUID id, UpdateStudentProfileRequest updateStudentProfile){
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(StudentError.NOT_FOUND));
        student.updateProfile(
                updateStudentProfile.educationLevel()
                ,updateStudentProfile.schoolYear()
                ,updateStudentProfile.institutionName());
        return new StudentProfileResponse(
                student.getEducationLevel(),
                student.getSchoolYear(),
                student.getInstitutionName());
    }
}
