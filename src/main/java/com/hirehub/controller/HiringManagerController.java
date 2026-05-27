package com.hirehub.controller;

import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.domain.enums.JobPostingStatus;
import com.hirehub.exception.ResourceNotFoundException;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.JobPostingRepository;
import com.hirehub.security.AuthenticatedUserDetails;
import java.util.EnumMap;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/hiring-manager")
@RequiredArgsConstructor
public class HiringManagerController {

    private final JobPostingRepository jobPostingRepository;
    private final ApplicationRepository applicationRepository;

    @GetMapping("/dashboard")
    String dashboard(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        var jobs = jobPostingRepository.findByHiringManagerIdOrderByCreatedAtDesc(user.id());
        var applications = applicationRepository.findForHiringManager(user.id());
        var stageCounts = new EnumMap<ApplicationStage, Long>(ApplicationStage.class);
        for (ApplicationStage stage : ApplicationStage.values()) {
            stageCounts.put(stage, 0L);
        }
        applications.forEach(application -> stageCounts.merge(application.getCurrentStage(), 1L, Long::sum));

        model.addAttribute("jobs", jobs);
        model.addAttribute("applications", applications);
        model.addAttribute("activeJobs", jobs.stream().filter(job -> job.getStatus() == JobPostingStatus.ACTIVE).count());
        model.addAttribute("stageCounts", stageCounts);
        return "hiring-manager/dashboard";
    }

    @GetMapping("/jobs")
    String jobs(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("jobs", jobPostingRepository.findByHiringManagerIdOrderByCreatedAtDesc(user.id()));
        return "hiring-manager/jobs/list";
    }

    @GetMapping("/applications")
    String applications(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("applications", applicationRepository.findForHiringManager(user.id()));
        return "hiring-manager/applications/list";
    }

    @GetMapping("/applications/{id}")
    String applicationDetail(@AuthenticationPrincipal AuthenticatedUserDetails user, @org.springframework.web.bind.annotation.PathVariable UUID id, Model model) {
        var application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (application.getJobPosting().getHiringManager() == null
                || !Objects.equals(application.getJobPosting().getHiringManager().getId(), user.id())) {
            throw new ResourceNotFoundException("Application not found");
        }
        model.addAttribute("application", application);
        return "hiring-manager/applications/detail";
    }

    @GetMapping("/analytics")
    String analytics(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        var jobs = jobPostingRepository.findByHiringManagerIdOrderByCreatedAtDesc(user.id());
        var applications = applicationRepository.findForHiringManager(user.id());
        var stageCounts = new EnumMap<ApplicationStage, Long>(ApplicationStage.class);
        for (ApplicationStage stage : ApplicationStage.values()) {
            stageCounts.put(stage, 0L);
        }
        applications.forEach(application -> stageCounts.merge(application.getCurrentStage(), 1L, Long::sum));

        model.addAttribute("jobs", jobs);
        model.addAttribute("applications", applications);
        model.addAttribute("totalApplications", applications.size());
        model.addAttribute("stageCounts", stageCounts);
        return "hiring-manager/analytics";
    }
}
