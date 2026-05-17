package com.hirehub.controller;

import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.domain.enums.Role;
import com.hirehub.repository.UserRepository;
import com.hirehub.security.AuthenticatedUserDetails;
import com.hirehub.service.ApplicationManagementService;
import java.time.Instant;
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
@RequestMapping("/hr/applications")
@RequiredArgsConstructor
public class HrApplicationController {

    private final ApplicationManagementService applicationManagementService;
    private final UserRepository userRepository;

    @GetMapping
    String list(@AuthenticationPrincipal AuthenticatedUserDetails user,
                @RequestParam(required = false) UUID jobId,
                @RequestParam(required = false) ApplicationStage stage,
                @RequestParam(required = false) UUID recruiterId,
                @RequestParam(required = false) Instant from,
                @RequestParam(required = false) Instant to,
                Model model) {
        model.addAttribute("columns", applicationManagementService.listForKanban(user.companyId(), jobId, stage, recruiterId, from, to));
        model.addAttribute("stages", ApplicationStage.values());
        return "hr/applications/list";
    }

    @GetMapping("/{id}")
    String detail(@AuthenticationPrincipal AuthenticatedUserDetails user, @PathVariable UUID id, Model model) {
        model.addAttribute("application", applicationManagementService.getDetail(id));
        model.addAttribute("recruiters", userRepository.findByCompanyIdAndRole(user.companyId(), Role.RECRUITER));
        return "hr/applications/detail";
    }

    @PostMapping("/{id}/stage")
    String moveStage(@AuthenticationPrincipal AuthenticatedUserDetails user,
                     @PathVariable UUID id,
                     @RequestParam ApplicationStage stage,
                     @RequestParam(required = false) String notes,
                     RedirectAttributes redirectAttributes) {
        applicationManagementService.moveStage(id, stage, user.id(), notes);
        redirectAttributes.addFlashAttribute("success", "Application stage updated.");
        return "redirect:/hr/applications/" + id;
    }

    @PostMapping("/{id}/assign-recruiter")
    String assignRecruiter(@PathVariable UUID id, @RequestParam UUID recruiterId, RedirectAttributes redirectAttributes) {
        applicationManagementService.assignRecruiter(id, recruiterId);
        redirectAttributes.addFlashAttribute("success", "Recruiter assigned.");
        return "redirect:/hr/applications/" + id;
    }

    @PostMapping("/{id}/reject")
    String reject(@AuthenticationPrincipal AuthenticatedUserDetails user,
                  @PathVariable UUID id,
                  @RequestParam String reason,
                  RedirectAttributes redirectAttributes) {
        applicationManagementService.reject(id, user.id(), reason);
        redirectAttributes.addFlashAttribute("success", "Application rejected.");
        return "redirect:/hr/applications/" + id;
    }

    @PostMapping("/{id}/withdraw")
    String withdraw(@AuthenticationPrincipal AuthenticatedUserDetails user,
                    @PathVariable UUID id,
                    @RequestParam(required = false) String notes,
                    RedirectAttributes redirectAttributes) {
        applicationManagementService.withdraw(id, user.id(), notes);
        redirectAttributes.addFlashAttribute("success", "Application withdrawn.");
        return "redirect:/hr/applications/" + id;
    }
}
