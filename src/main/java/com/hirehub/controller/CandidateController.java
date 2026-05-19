package com.hirehub.controller;

import com.hirehub.domain.enums.ApplicationSource;
import com.hirehub.dto.candidate.SubmitApplicationRequest;
import com.hirehub.security.AuthenticatedUserDetails;
import com.hirehub.service.CandidateApplicationService;
import jakarta.validation.Valid;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/candidate")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateApplicationService candidateService;

    @GetMapping("/dashboard")
    String dashboard(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("dashboard", candidateService.dashboard(user.id()));
        return "candidate/dashboard";
    }

    @GetMapping("/jobs")
    String jobs(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("jobs", candidateService.browseJobs(q));
        model.addAttribute("q", q);
        return "candidate/jobs/list";
    }

    @GetMapping("/jobs/{id}")
    String jobDetail(@PathVariable UUID id, Model model) {
        model.addAttribute("job", candidateService.getJob(id));
        return "candidate/jobs/detail";
    }

    @GetMapping("/jobs/{id}/apply")
    String apply(@PathVariable UUID id, Model model) {
        model.addAttribute("job", candidateService.getJob(id));
        model.addAttribute("applicationRequest", new SubmitApplicationRequest(0, null, null, 30, ApplicationSource.DIRECT, ""));
        model.addAttribute("sources", ApplicationSource.values());
        return "candidate/jobs/apply";
    }

    @PostMapping("/jobs/{id}/apply")
    String submit(@AuthenticationPrincipal AuthenticatedUserDetails user,
                  @PathVariable UUID id,
                  @Valid SubmitApplicationRequest request,
                  @RequestParam(required = false) MultipartFile resume,
                  RedirectAttributes redirectAttributes) {
        candidateService.submitApplication(user.id(), id, request, resume);
        redirectAttributes.addFlashAttribute("success", "Application submitted.");
        return "redirect:/candidate/applications";
    }

    @GetMapping("/applications")
    String applications(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("applications", candidateService.myApplications(user.id()));
        return "candidate/applications/list";
    }

    @GetMapping("/applications/{id}")
    String applicationDetail(@PathVariable UUID id, Model model) {
        model.addAttribute("application", candidateService.applicationDetail(id));
        return "candidate/applications/detail";
    }

    @GetMapping("/interviews")
    String interviews(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("interviews", candidateService.myInterviews(user.id()));
        return "candidate/interviews/list";
    }

    @GetMapping("/offers")
    String offers(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("offers", candidateService.myOffers(user.id()));
        return "candidate/offers/list";
    }

    @GetMapping("/offers/{id}")
    String offerDetail(@AuthenticationPrincipal AuthenticatedUserDetails user, @PathVariable UUID id, Model model) {
        model.addAttribute("offer", candidateService.offerDetail(user.id(), id));
        return "candidate/offers/view";
    }

    @PostMapping("/offers/{id}/accept")
    String acceptOffer(@AuthenticationPrincipal AuthenticatedUserDetails user, @PathVariable UUID id, RedirectAttributes redirectAttributes) {
        candidateService.acceptOffer(user.id(), id);
        redirectAttributes.addFlashAttribute("success", "Offer accepted.");
        return "redirect:/candidate/offers";
    }

    @PostMapping("/offers/{id}/decline")
    String declineOffer(@AuthenticationPrincipal AuthenticatedUserDetails user, @PathVariable UUID id, @RequestParam(required = false) String reason, RedirectAttributes redirectAttributes) {
        candidateService.declineOffer(user.id(), id, reason);
        redirectAttributes.addFlashAttribute("success", "Offer declined.");
        return "redirect:/candidate/offers";
    }
}
