package ua.security.center.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.security.center.domain.entity.QuizSubmission;

import java.util.List;
import java.util.UUID;

@Repository
public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, UUID> {

    List<QuizSubmission> findByUserId(UUID userId);

    List<QuizSubmission> findByQuizId(UUID quizId);
}
