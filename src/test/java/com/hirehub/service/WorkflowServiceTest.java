package com.hirehub.service;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.entity.User;
import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.event.ApplicationStageChangedEvent;
import com.hirehub.exception.WorkflowException;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.ApplicationStageHistoryRepository;
import com.hirehub.service.impl.WorkflowServiceImpl;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WorkflowServiceTest {

    private final ApplicationRepository applicationRepository = mock(ApplicationRepository.class);
    private final ApplicationStageHistoryRepository historyRepository = mock(ApplicationStageHistoryRepository.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    private final WorkflowService service = new WorkflowServiceImpl(applicationRepository, historyRepository, eventPublisher);

    @Test
    void validTransitionCreatesHistoryAndPublishesEvent() {
        Application app = Application.builder().id(UUID.randomUUID()).currentStage(ApplicationStage.APPLIED).build();
        User user = User.builder().id(UUID.randomUUID()).build();
        when(applicationRepository.save(any(Application.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Application updated = service.transition(app, ApplicationStage.SCREENING, user, "Initial review");

        assertEquals(ApplicationStage.SCREENING, updated.getCurrentStage());
        verify(historyRepository).save(any());
        verify(eventPublisher).publishEvent(any(ApplicationStageChangedEvent.class));
    }

    @Test
    void invalidTransitionThrowsWorkflowException() {
        Application app = Application.builder().id(UUID.randomUUID()).currentStage(ApplicationStage.APPLIED).build();
        User user = User.builder().id(UUID.randomUUID()).build();

        assertThrows(WorkflowException.class, () -> service.transition(app, ApplicationStage.HIRED, user, "Too soon"));
    }
}
