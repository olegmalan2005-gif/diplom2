package ua.security.center.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.security.center.domain.entity.AdminReviewLog;
import ua.security.center.domain.entity.AppUser;
import ua.security.center.domain.enums.ReviewAction;
import ua.security.center.domain.enums.VolunteerStatus;
import ua.security.center.dto.request.ReviewRequest;
import ua.security.center.dto.response.UserResponse;
import ua.security.center.repository.AdminReviewLogRepository;
import ua.security.center.repository.AppUserRepository;
import ua.security.center.security.CustomUserDetails;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AppUserRepository userRepository;
    private final AdminReviewLogRepository reviewLogRepository;

    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByStatus(VolunteerStatus status) {
        List<AppUser> users;
        if (status == null) {
            users = userRepository.findAll();
        } else {
            users = userRepository.findByVolunteerStatus(status);
        }
        return users.stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID userId) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToUserResponse(user);
    }

    @Transactional
    public UserResponse reviewUser(UUID userId, ReviewRequest request) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        CustomUserDetails adminDetails = (CustomUserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        UUID adminId = adminDetails.getId();

        switch (request.getAction()) {
            case APPROVE:
                user.setVolunteerStatus(VolunteerStatus.APPROVED);
                break;
            case REJECT:
                user.setVolunteerStatus(VolunteerStatus.PENDING);
                break;
            case BLOCK:
                user.setVolunteerStatus(VolunteerStatus.BLOCKED);
                break;
            case UNBLOCK:
                user.setVolunteerStatus(VolunteerStatus.PENDING);
                break;
        }

        userRepository.save(user);

        AdminReviewLog log = AdminReviewLog.builder()
                .adminId(adminId)
                .userId(userId)
                .action(request.getAction())
                .note(request.getNote())
                .build();
        reviewLogRepository.save(log);

        return mapToUserResponse(user);
    }

    private UserResponse mapToUserResponse(AppUser user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .volunteerStatus(user.getVolunteerStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
