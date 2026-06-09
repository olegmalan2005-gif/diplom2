package ua.security.center.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.security.center.dto.request.QuizSubmitRequest;
import ua.security.center.dto.response.*;
import ua.security.center.service.ContentService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ContentController {

    private final ContentService contentService;

    @GetMapping("/modules")
    public ResponseEntity<List<LearningModuleResponse>> getModules() {
        List<LearningModuleResponse> modules = contentService.getModules();
        return ResponseEntity.ok(modules);
    }

    @GetMapping("/modules/{id}")
    public ResponseEntity<LearningModuleResponse> getModuleById(@PathVariable UUID id) {
        LearningModuleResponse module = contentService.getModuleById(id);
        return ResponseEntity.ok(module);
    }

    @GetMapping("/checklists")
    public ResponseEntity<List<ChecklistResponse>> getChecklists() {
        List<ChecklistResponse> checklists = contentService.getChecklists();
        return ResponseEntity.ok(checklists);
    }

    @GetMapping("/quizzes")
    public ResponseEntity<List<QuizResponse>> getQuizzes() {
        List<QuizResponse> quizzes = contentService.getQuizzes();
        return ResponseEntity.ok(quizzes);
    }

    @GetMapping("/quizzes/{id}")
    public ResponseEntity<QuizDetailResponse> getQuizById(@PathVariable UUID id) {
        QuizDetailResponse quiz = contentService.getQuizById(id);
        return ResponseEntity.ok(quiz);
    }

    @PostMapping("/quizzes/{id}/submit")
    public ResponseEntity<QuizSubmissionResponse> submitQuiz(
            @PathVariable UUID id,
            @Valid @RequestBody QuizSubmitRequest request) {
        QuizSubmissionResponse submission = contentService.submitQuiz(id, request);
        return ResponseEntity.ok(submission);
    }
}
