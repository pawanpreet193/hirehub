package com.hirehub.repository;

import com.hirehub.domain.entity.ApplicationStageHistory;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationStageHistoryRepository extends JpaRepository<ApplicationStageHistory, UUID> {
    List<ApplicationStageHistory> findByApplicationIdOrderByCreatedAtAsc(UUID applicationId);
}
