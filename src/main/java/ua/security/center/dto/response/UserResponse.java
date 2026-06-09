package ua.security.center.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ua.security.center.domain.enums.UserRole;
import ua.security.center.domain.enums.VolunteerStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private UUID id;
    private String email;
    private String fullName;
    private UserRole role;
    private VolunteerStatus volunteerStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
