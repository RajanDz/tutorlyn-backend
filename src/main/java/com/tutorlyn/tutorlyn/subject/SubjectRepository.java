package com.tutorlyn.tutorlyn.subject;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Integer> {

    List<Subject> findTop10ByNameStartingWithOrderByNameAsc(String prefix);
}
