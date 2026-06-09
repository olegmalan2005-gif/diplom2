package ua.security.center.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.security.center.domain.enums.VolunteerStatus;
import ua.security.center.dto.request.ReviewRequest;
import ua.security.center.dto.response.UserResponse;
import ua.security.center.service.AdminService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getUsers(
            @RequestParam(required = false) VolunteerStatus status) {
        List<UserResponse> users = adminService.getUsersByStatus(status);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        UserResponse user = adminService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/users/{id}/review")
    public ResponseEntity<UserResponse> reviewUser(
            @PathVariable UUID id,
            @Valid @RequestBody ReviewRequest request) {
        UserResponse user = adminService.reviewUser(id, request);
        return ResponseEntity.ok(user);
    }
}
