package com.hirehub.controller;

import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.CompanyRepository;
import com.hirehub.repository.UserRepository;
import com.hirehub.repository.WorkflowConfigurationRepository;
import com.hirehub.security.AuthenticatedUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/hr")
@RequiredArgsConstructor
public class HrAdministrationController {

    private final ApplicationRepository applicationRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final WorkflowConfigurationRepository workflowConfigurationRepository;

    @GetMapping("/candidates")
    String candidates(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("applications", user.companyId() == null ? java.util.List.of() : applicationRepository.findForCompany(user.companyId()));
        return "hr/candidates/list";
    }

    @GetMapping("/team")
    String team(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("teamMembers", user.companyId() == null ? java.util.List.of() : userRepository.findByCompanyIdOrderByRoleAscFullNameAsc(user.companyId()));
        return "hr/team/list";
    }

    @GetMapping("/settings")
    String settings(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("company", user.companyId() == null ? null : companyRepository.findById(user.companyId()).orElse(null));
        model.addAttribute("workflows", user.companyId() == null ? java.util.List.of() : workflowConfigurationRepository.findByCompanyId(user.companyId()));
        return "hr/settings/view";
    }
}
