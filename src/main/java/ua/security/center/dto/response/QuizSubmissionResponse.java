package ua.security.center.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizSubmissionResponse {

    private UUID id;
    private UUID quizId;
    private String quizTitle;
    private List<Integer> answers;
    private Double score;
    private LocalDateTime submittedAt;
}
