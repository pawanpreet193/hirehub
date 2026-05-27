package com.hirehub.controller;

import com.hirehub.domain.enums.ExperienceLevel;
import com.hirehub.domain.enums.JobPostingStatus;
import com.hirehub.domain.enums.JobType;
import com.hirehub.dto.hr.CreateJobPostingRequest;
import com.hirehub.security.AuthenticatedUserDetails;
import com.hirehub.service.JobPostingService;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/hr")
@RequiredArgsConstructor
public class HrController {

    private final JobPostingService jobPostingService;

    @GetMapping("/dashboard")
    String dashboard(@AuthenticationPrincipal AuthenticatedUserDetails user, Model model) {
        model.addAttribute("dashboard", jobPostingService.getHrDashboard(user.companyId()));
        return "hr/dashboard";
    }

    @GetMapping("/jobs")
    String jobs(@AuthenticationPrincipal AuthenticatedUserDetails user,
                @RequestParam(required = false) JobPostingStatus status,
                @RequestParam(required = false) String department,
                @RequestParam(required = false) String location,
                @RequestParam(defaultValue = "0") int page,
                Model model) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), 10);
        model.addAttribute("jobs", jobPostingService.listJobs(user.companyId(), status, department, location, pageable));
        model.addAttribute("statuses", JobPostingStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("department", department);
        model.addAttribute("location", location);
        return "hr/jobs/list";
    }

    @GetMapping("/jobs/new")
    String newJob(Model model) {
        populateForm(model, new CreateJobPostingRequest("", "", "", JobType.FULL_TIME, ExperienceLevel.MID, null, null, "USD", JobPostingStatus.ACTIVE, "", "", "", 100, null, null, false), false);
        return "hr/jobs/form";
    }

    @PostMapping("/jobs")
    String createJob(@AuthenticationPrincipal AuthenticatedUserDetails user,
                     @Valid @ModelAttribute("jobRequest") CreateJobPostingRequest request,
                     BindingResult bindingResult,
                     Model model,
                     RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateForm(model, request, false);
            return "hr/jobs/form";
        }
        jobPostingService.createJob(user.companyId(), user.id(), request);
        redirectAttributes.addFlashAttribute("success", "Job posting created.");
        return "redirect:/hr/jobs";
    }

    @GetMapping("/jobs/{id}/edit")
    String editJob(@PathVariable UUID id, Model model) {
        var job = jobPostingService.getJob(id);
        populateForm(model, new CreateJobPostingRequest(
                job.title(), job.department(), job.location(), job.jobType(), job.experienceLevel(),
                job.salaryMin(), job.salaryMax(), job.currency(), job.status(), "", "",
                String.join(", ", job.skillsRequired()), null, toLocalDateTime(job.closesAt()), null, job.remote()), true);
        model.addAttribute("jobId", id);
        return "hr/jobs/form";
    }

    @PutMapping("/jobs/{id}")
    String updateJob(@PathVariable UUID id,
                     @Valid @ModelAttribute("jobRequest") CreateJobPostingRequest request,
                     BindingResult bindingResult,
                     Model model,
                     RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("jobId", id);
            populateForm(model, request, true);
            return "hr/jobs/form";
        }
        jobPostingService.updateJob(id, request);
        redirectAttributes.addFlashAttribute("success", "Job posting updated.");
        return "redirect:/hr/jobs";
    }

    @PostMapping("/jobs/{id}/status")
    String changeStatus(@PathVariable UUID id, @RequestParam JobPostingStatus status, RedirectAttributes redirectAttributes) {
        jobPostingService.changeStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "Job status updated.");
        return "redirect:/hr/jobs";
    }

    @DeleteMapping("/jobs/{id}")
    String deleteJob(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        jobPostingService.softDelete(id);
        redirectAttributes.addFlashAttribute("success", "Job posting closed.");
        return "redirect:/hr/jobs";
    }

    private void populateForm(Model model, CreateJobPostingRequest request, boolean edit) {
        model.addAttribute("jobRequest", request);
        model.addAttribute("edit", edit);
        model.addAttribute("jobTypes", JobType.values());
        model.addAttribute("experienceLevels", ExperienceLevel.values());
        model.addAttribute("statuses", JobPostingStatus.values());
    }

    private LocalDateTime toLocalDateTime(java.time.Instant instant) {
        return instant == null ? null : LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
