package ua.security.center.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.security.center.domain.entity.*;
import ua.security.center.domain.enums.AccessLevel;
import ua.security.center.domain.enums.VolunteerStatus;
import ua.security.center.dto.request.QuizSubmitRequest;
import ua.security.center.dto.response.*;
import ua.security.center.repository.*;
import ua.security.center.security.CustomUserDetails;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContentService {

    private final LearningModuleRepository moduleRepository;
    private final ChecklistRepository checklistRepository;
    private final QuizRepository quizRepository;
    private final QuizSubmissionRepository submissionRepository;
    private final AppUserRepository userRepository;

    @Transactional(readOnly = true)
    public List<LearningModuleResponse> getModules() {
        CustomUserDetails userDetails = getCurrentUserDetails();
        VolunteerStatus status = VolunteerStatus.valueOf(userDetails.getVolunteerStatus());

        List<LearningModule> modules;
        if (status == VolunteerStatus.APPROVED) {
            modules = moduleRepository.findAll();
        } else {
            modules = moduleRepository.findByAccessLevel(AccessLevel.INTRO_ONLY);
        }

        return modules.stream()
                .map(this::mapToModuleResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LearningModuleResponse getModuleById(UUID id) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        VolunteerStatus status = VolunteerStatus.valueOf(userDetails.getVolunteerStatus());

        LearningModule module = moduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        if (status != VolunteerStatus.APPROVED && module.getAccessLevel() != AccessLevel.INTRO_ONLY) {
            throw new RuntimeException("Access denied. Awaiting approval.");
        }

        return mapToModuleResponse(module);
    }

    @Transactional(readOnly = true)
    public List<ChecklistResponse> getChecklists() {
        CustomUserDetails userDetails = getCurrentUserDetails();
        VolunteerStatus status = VolunteerStatus.valueOf(userDetails.getVolunteerStatus());

        if (status != VolunteerStatus.APPROVED) {
            throw new RuntimeException("Access denied. Only approved volunteers can access checklists.");
        }

        return checklistRepository.findAll().stream()
                .map(this::mapToChecklistResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<QuizResponse> getQuizzes() {
        CustomUserDetails userDetails = getCurrentUserDetails();
        VolunteerStatus status = VolunteerStatus.valueOf(userDetails.getVolunteerStatus());

        if (status != VolunteerStatus.APPROVED) {
            throw new RuntimeException("Access denied. Only approved volunteers can access quizzes.");
        }

        return quizRepository.findAll().stream()
                .map(this::mapToQuizResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public QuizDetailResponse getQuizById(UUID id) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        VolunteerStatus status = VolunteerStatus.valueOf(userDetails.getVolunteerStatus());

        if (status != VolunteerStatus.APPROVED) {
            throw new RuntimeException("Access denied. Only approved volunteers can access quizzes.");
        }

        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        return mapToQuizDetailResponse(quiz);
    }

    @Transactional
    public QuizSubmissionResponse submitQuiz(UUID quizId, QuizSubmitRequest request) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        VolunteerStatus status = VolunteerStatus.valueOf(userDetails.getVolunteerStatus());

        if (status != VolunteerStatus.APPROVED) {
            throw new RuntimeException("Access denied. Only approved volunteers can submit quizzes.");
        }

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        double score = calculateScore(quiz, request.getAnswers());

        QuizSubmission submission = QuizSubmission.builder()
                .userId(userDetails.getId())
                .quizId(quizId)
                .answers(request.getAnswers())
                .score(score)
                .build();

        submission = submissionRepository.save(submission);

        return QuizSubmissionResponse.builder()
                .id(submission.getId())
                .quizId(quizId)
                .quizTitle(quiz.getTitle())
                .answers(submission.getAnswers())
                .score(submission.getScore())
                .submittedAt(submission.getSubmittedAt())
                .build();
    }

    private double calculateScore(Quiz quiz, List<Integer> answers) {
        if (answers.size() != quiz.getQuestions().size()) {
            throw new RuntimeException("Invalid number of answers");
        }

        int correct = 0;
        List<Quiz.QuizQuestion> questions = quiz.getQuestions();

        for (int i = 0; i < questions.size(); i++) {
            if (i < answers.size() && answers.get(i).equals(questions.get(i).getCorrectOptionIndex())) {
                correct++;
            }
        }

        return (double) correct / questions.size() * 100.0;
    }

    private CustomUserDetails getCurrentUserDetails() {
        return (CustomUserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
    }

    private LearningModuleResponse mapToModuleResponse(LearningModule module) {
        return LearningModuleResponse.builder()
                .id(module.getId())
                .title(module.getTitle())
                .shortDescription(module.getShortDescription())
                .content(module.getContent())
                .accessLevel(module.getAccessLevel())
                .createdAt(module.getCreatedAt())
                .build();
    }

    private ChecklistResponse mapToChecklistResponse(Checklist checklist) {
        return ChecklistResponse.builder()
                .id(checklist.getId())
                .title(checklist.getTitle())
                .items(checklist.getItems())
                .createdAt(checklist.getCreatedAt())
                .build();
    }

    private QuizResponse mapToQuizResponse(Quiz quiz) {
        return QuizResponse.builder()
                .id(quiz.getId())
                .title(quiz.getTitle())
                .questionCount(quiz.getQuestions().size())
                .createdAt(quiz.getCreatedAt())
                .build();
    }

    private QuizDetailResponse mapToQuizDetailResponse(Quiz quiz) {
        List<QuizDetailResponse.QuestionResponse> questions = quiz.getQuestions().stream()
                .map(q -> QuizDetailResponse.QuestionResponse.builder()
                        .question(q.getQuestion())
                        .options(q.getOptions())
                        .build())
                .collect(Collectors.toList());

        return QuizDetailResponse.builder()
                .id(quiz.getId())
                .title(quiz.getTitle())
                .questions(questions)
                .createdAt(quiz.getCreatedAt())
                .build();
    }
}
