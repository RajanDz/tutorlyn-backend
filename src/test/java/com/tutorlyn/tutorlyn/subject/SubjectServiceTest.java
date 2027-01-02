package com.tutorlyn.tutorlyn.subject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubjectServiceTest {

    @Mock
    private SubjectRepository subjectRepository;

    @InjectMocks
    private SubjectService subjectService;

    @Test
    void findSubjectsByPrefix_prefixWithSpaces_returnsTrimmedMatches() {
        Subject subject = new Subject("Matematika");
        when(subjectRepository.findTop10ByNameStartingWithOrderByNameAsc("Mate")).thenReturn(List.of(subject));

        List<SubjectResponse> result = subjectService.findSubjectsByPrefix(" Mate");

        SubjectResponse expectedResult = new SubjectResponse(null, "Matematika");

        assertEquals(List.of(expectedResult), result);
    }

    @Test
    void findSubjectsByPrefix_blankPrefix_returnsEmptyList() {
        List<SubjectResponse> subjectResponses = subjectService.findSubjectsByPrefix("  ");

        verify(subjectRepository, never()).findTop10ByNameStartingWithOrderByNameAsc(any());

        assertEquals(List.of(), subjectResponses);
    }
}