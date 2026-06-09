package ua.security.center.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.security.center.domain.entity.AdminReviewLog;

import java.util.List;
import java.util.UUID;

@Repository
public interface AdminReviewLogRepository extends JpaRepository<AdminReviewLog, UUID> {

    List<AdminReviewLog> findByUserIdOrderByCreatedAtDesc(UUID userId);

    List<AdminReviewLog> findByAdminIdOrderByCreatedAtDesc(UUID adminId);
}
