package com.hirehub.controller;

import com.hirehub.repository.InterviewRepository;
import com.hirehub.security.AuthenticatedUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/interviewer")
@RequiredArgsConstructor
public class InterviewerController {

    private final InterviewRepository interviewRepository;

    @GetMapping("/dashboard")
    String dashboard(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("interviews", interviewRepository.findAssignedToInterviewer(user.id()));
        return "interviewer/dashboard";
    }

    @GetMapping({"/interviews", "/scorecards"})
    String interviews(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("interviews", interviewRepository.findAssignedToInterviewer(user.id()));
        return "interviewer/dashboard";
    }
}
