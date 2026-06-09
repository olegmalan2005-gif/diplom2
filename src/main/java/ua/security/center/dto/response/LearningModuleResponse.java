package ua.security.center.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ua.security.center.domain.enums.AccessLevel;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningModuleResponse {

    private UUID id;
    private String title;
    private String shortDescription;
    private String content;
    private AccessLevel accessLevel;
    private LocalDateTime createdAt;
}
