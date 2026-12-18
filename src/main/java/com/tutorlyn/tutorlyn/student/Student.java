package com.tutorlyn.tutorlyn.student;


import com.tutorlyn.tutorlyn.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "students")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Student {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id")
    @MapsId
    private User user;

    @Column(name = "education_level", length = 20, nullable = true)
    @Enumerated(EnumType.STRING)
    private EducationLevel educationLevel;

    @Column(name = "school_year", nullable = true)
    private Byte schoolYear;

    @Column(name = "institution_name", nullable = true)
    private String institutionName;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = true)
    private Instant updatedAt;

    public Student(User user) {
        this.user = user;
    }

    public void updateStudentProfile(EducationLevel educationLevel, Byte schoolYear,String institutionName){
            this.educationLevel = educationLevel;
            this.schoolYear = schoolYear;
            this.institutionName = institutionName;
    }
}
