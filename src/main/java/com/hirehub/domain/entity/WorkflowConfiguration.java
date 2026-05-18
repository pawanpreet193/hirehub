package com.hirehub.domain.entity;

import com.hirehub.domain.enums.ApplicationStage;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "workflow_configurations")
public class WorkflowConfiguration extends AuditableEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "name", nullable = false)
    private String name;

    @ElementCollection(targetClass = ApplicationStage.class)
    @CollectionTable(
            name = "workflow_configuration_stages",
            joinColumns = @JoinColumn(name = "workflow_configuration_id")
    )
    @Enumerated(EnumType.STRING)
    @OrderColumn(name = "stage_order")
    @Column(name = "stage", nullable = false)
    @Builder.Default
    private List<ApplicationStage> stages = new ArrayList<>();

    @Builder.Default
    @Column(name = "default_configuration", nullable = false)
    private boolean defaultConfiguration = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdByUser;
}