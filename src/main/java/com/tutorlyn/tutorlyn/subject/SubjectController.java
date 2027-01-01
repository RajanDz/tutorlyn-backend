package com.tutorlyn.tutorlyn.subject;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/v1/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService subjectService;

    @GetMapping
    public ResponseEntity<List<SubjectResponse>> findByPrefix(@RequestParam("q") String prefix) {
        List<SubjectResponse> subjectsList = subjectService.findSubjectsByPrefix(prefix);
        return ResponseEntity.ok(subjectsList);
    }
}
