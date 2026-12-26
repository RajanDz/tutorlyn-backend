package com.tutorlyn.tutorlyn.professor;

import com.tutorlyn.tutorlyn.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "professors")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Professor {

    @Id
    private UUID id;

    @JoinColumn(name = "id")
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    private User user;

    @Column(name = "headline", length = 100)
    private String headline;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "hourly_rate", precision = 10, scale = 2)
    private BigDecimal hourlyRate;

    @Column(name = "years_of_experience")
    private Byte yearsOfExperience;

    @Column(name = "teaches_online")
    private boolean teachesOnline;

    @Column(name = "teaches_at_home")
    private boolean teachesAtHome;

    @Column(name = "travels_to_student")
    private boolean travelsToStudent;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private Instant updatedAt;

    public Professor(User user) {
        this.user = user;
    }

    public void updateProfile(
            String headline,
            String bio,
            BigDecimal hourlyRate,
            Byte yearsOfExperience,
            Boolean teachesOnline,
            Boolean teachesAtHome,
            Boolean travelsToStudent
    ) {
        this.headline = headline;
        this.bio = bio;
        this.hourlyRate = hourlyRate;
        this.yearsOfExperience = yearsOfExperience;
        this.teachesOnline = teachesOnline;
        this.teachesAtHome = teachesAtHome;
        this.travelsToStudent = travelsToStudent;
    }
}
