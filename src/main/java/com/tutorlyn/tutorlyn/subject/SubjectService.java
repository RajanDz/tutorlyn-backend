package com.tutorlyn.tutorlyn.subject;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository subjectRepository;

    @Transactional(readOnly = true)
    public List<SubjectResponse> findSubjectsByPrefix(String prefix) {
        String trimmed = prefix.trim();
        if (trimmed.isEmpty()) {
            return List.of();
        }
        return subjectRepository.findTop10ByNameStartingWithOrderByNameAsc(trimmed)
                .stream()
                .map(SubjectResponse::from)
                .toList();
    }
}
