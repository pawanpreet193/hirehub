package com.hirehub.controller;

import com.hirehub.domain.enums.InterviewRecommendation;
import com.hirehub.dto.scorecard.SubmitScorecardRequest;
import com.hirehub.repository.InterviewRepository;
import com.hirehub.security.AuthenticatedUserDetails;
import com.hirehub.service.ScorecardAggregationService;
import com.hirehub.service.ScorecardService;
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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/scorecards")
@RequiredArgsConstructor
public class ScorecardController {

    private final ScorecardService scorecardService;
    private final ScorecardAggregationService aggregationService;
    private final InterviewRepository interviewRepository;

    @GetMapping("/interview/{interviewId}")
    String form(@AuthenticationPrincipal AuthenticatedUserDetails user, @PathVariable UUID interviewId, Model model) {
        model.addAttribute("interview", interviewRepository.findDetailById(interviewId).orElseThrow());
        model.addAttribute("existing", scorecardService.getForInterview(interviewId, user.id()).orElse(null));
        model.addAttribute("recommendations", InterviewRecommendation.values());
        model.addAttribute("dimensions", java.util.List.of("overallRating", "technicalSkills", "communication", "problemSolving", "cultureFit"));
        return "interviewer/scorecard-form";
    }

    @PostMapping
    String submit(@AuthenticationPrincipal AuthenticatedUserDetails user,
                  @Valid SubmitScorecardRequest request,
                  RedirectAttributes redirectAttributes) {
        scorecardService.submit(user.id(), request);
        redirectAttributes.addFlashAttribute("success", "Scorecard submitted.");
        return "redirect:/interviewer/dashboard";
    }

    @GetMapping("/application/{applicationId}")
    @ResponseBody
    Object aggregate(@PathVariable UUID applicationId) {
        return aggregationService.aggregateForApplication(applicationId);
    }
}
