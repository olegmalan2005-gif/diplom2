package ua.security.center.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.security.center.domain.entity.LearningModule;
import ua.security.center.domain.enums.AccessLevel;

import java.util.List;
import java.util.UUID;

@Repository
public interface LearningModuleRepository extends JpaRepository<LearningModule, UUID> {

    List<LearningModule> findByAccessLevel(AccessLevel accessLevel);
    boolean existsByTitle(String title);
}
