package com.hirehub.controller;

import com.hirehub.domain.enums.InterviewType;
import com.hirehub.domain.enums.Role;
import com.hirehub.dto.interview.ScheduleInterviewRequest;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.UserRepository;
import com.hirehub.security.AuthenticatedUserDetails;
import com.hirehub.service.InterviewService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;

    @GetMapping
    String list(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("interviews", interviewService.list(user.companyId(), user.id()));
        model.addAttribute("types", InterviewType.values());
        model.addAttribute("interviewers", userRepository.findByCompanyIdAndRole(user.companyId(), Role.INTERVIEWER));
        model.addAttribute("applications", applicationRepository.searchForHr(user.companyId(), null, null, null, null, null));
        return "interviews/list";
    }

    @GetMapping("/calendar")
    String calendar(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("interviews", interviewService.list(user.companyId(), user.id()));
        model.addAttribute("types", InterviewType.values());
        model.addAttribute("interviewers", userRepository.findByCompanyIdAndRole(user.companyId(), Role.INTERVIEWER));
        model.addAttribute("applications", applicationRepository.searchForHr(user.companyId(), null, null, null, null, null));
        return "interviews/calendar";
    }

    @PostMapping
    String schedule(@AuthenticationPrincipal AuthenticatedUserDetails user,
                    @Valid ScheduleInterviewRequest request,
                    RedirectAttributes redirectAttributes) {
        interviewService.schedule(request, user.id());
        redirectAttributes.addFlashAttribute("success", "Interview scheduled.");
        return "redirect:/interviews";
    }

    @PutMapping("/{id}")
    String reschedule(@PathVariable UUID id, @RequestParam Instant scheduledAt, RedirectAttributes redirectAttributes) {
        interviewService.reschedule(id, scheduledAt);
        redirectAttributes.addFlashAttribute("success", "Interview rescheduled.");
        return "redirect:/interviews";
    }

    @PostMapping("/{id}/cancel")
    String cancel(@PathVariable UUID id, @RequestParam String reason, RedirectAttributes redirectAttributes) {
        interviewService.cancel(id, reason);
        redirectAttributes.addFlashAttribute("success", "Interview cancelled.");
        return "redirect:/interviews";
    }

    @PostMapping("/{id}/complete")
    String complete(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        interviewService.complete(id);
        redirectAttributes.addFlashAttribute("success", "Interview completed.");
        return "redirect:/interviews";
    }

    @GetMapping("/availability")
    @ResponseBody
    List<?> availability(@RequestParam UUID interviewerId, @RequestParam Instant start, @RequestParam Instant end) {
        return interviewService.availability(interviewerId, start, end);
    }
}
