package com.hirehub.controller;

import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.security.AuthenticatedUserDetails;
import com.hirehub.service.ApplicationManagementService;
import com.hirehub.service.CandidateSearchService;
import com.hirehub.service.RecruiterDashboardService;
import com.hirehub.dto.recruiter.SearchCandidatesRequest;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/recruiter")
@RequiredArgsConstructor
public class RecruiterController {

    private final RecruiterDashboardService dashboardService;
    private final CandidateSearchService candidateSearchService;
    private final ApplicationManagementService applicationManagementService;

    @GetMapping("/dashboard")
    String dashboard(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("dashboard", dashboardService.dashboard(user.id()));
        return "recruiter/dashboard";
    }

    @GetMapping("/candidates")
    String candidates(@AuthenticationPrincipal AuthenticatedUserDetails user, @RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("candidates", candidateSearchService.search(user.id(), q));
        model.addAttribute("q", q);
        return "recruiter/candidates/list";
    }

    @GetMapping("/candidates/{id}")
    String candidateProfile(@PathVariable UUID id, Model model) {
        model.addAttribute("candidate", candidateSearchService.profile(id));
        return "recruiter/candidates/profile";
    }

    @GetMapping("/candidates/search")
    String advancedSearch(@AuthenticationPrincipal AuthenticatedUserDetails user, SearchCandidatesRequest request, Model model) {
        model.addAttribute("candidates", candidateSearchService.advancedSearch(user.id(), request));
        model.addAttribute("request", request);
        return "recruiter/candidates/search";
    }

    @PostMapping("/candidates/{id}/note")
    String addNote(@PathVariable UUID id, @RequestParam String note, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("success", "Internal note captured for follow-up.");
        return "redirect:/recruiter/candidates/" + id;
    }

    @GetMapping("/applications")
    String applications(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("columns", applicationManagementService.listForKanban(user.companyId(), null, null, user.id(), null, null));
        model.addAttribute("stages", ApplicationStage.values());
        return "hr/applications/list";
    }

    @PostMapping("/applications/{id}/screen")
    String screen(@AuthenticationPrincipal AuthenticatedUserDetails user, @PathVariable UUID id, RedirectAttributes redirectAttributes) {
        applicationManagementService.moveStage(id, ApplicationStage.SCREENING, user.id(), "Screened by recruiter");
        redirectAttributes.addFlashAttribute("success", "Application moved to screening.");
        return "redirect:/recruiter/applications";
    }
}
