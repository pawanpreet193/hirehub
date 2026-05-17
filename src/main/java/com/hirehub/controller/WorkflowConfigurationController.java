package com.hirehub.controller;

import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.security.AuthenticatedUserDetails;
import com.hirehub.service.WorkflowConfigurationService;
import java.util.List;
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
@RequestMapping("/hr/workflow/configurations")
@RequiredArgsConstructor
public class WorkflowConfigurationController {

    private final WorkflowConfigurationService service;

    @GetMapping
    String configure(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("configs", service.list(user.companyId()));
        model.addAttribute("stages", ApplicationStage.values());
        return "hr/workflow/configure";
    }

    @PostMapping
    String create(@AuthenticationPrincipal AuthenticatedUserDetails user,
                  @RequestParam String name,
                  @RequestParam List<ApplicationStage> stages,
                  RedirectAttributes redirectAttributes) {
        service.create(user.companyId(), user.id(), name, stages);
        redirectAttributes.addFlashAttribute("success", "Workflow created.");
        return "redirect:/hr/workflow/configurations";
    }

    @PostMapping("/{id}/set-default")
    String setDefault(@AuthenticationPrincipal AuthenticatedUserDetails user, @PathVariable UUID id, RedirectAttributes redirectAttributes) {
        service.setDefault(user.companyId(), id);
        redirectAttributes.addFlashAttribute("success", "Default workflow updated.");
        return "redirect:/hr/workflow/configurations";
    }

    @PostMapping("/{id}/delete")
    String delete(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute("success", "Workflow deleted.");
        return "redirect:/hr/workflow/configurations";
    }
}
