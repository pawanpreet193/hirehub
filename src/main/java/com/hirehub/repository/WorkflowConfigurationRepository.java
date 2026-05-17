package com.hirehub.repository;

import com.hirehub.domain.entity.WorkflowConfiguration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowConfigurationRepository extends JpaRepository<WorkflowConfiguration, UUID> {
    List<WorkflowConfiguration> findByCompanyId(UUID companyId);
    Optional<WorkflowConfiguration> findByCompanyIdAndDefaultConfigurationTrue(UUID companyId);
}
