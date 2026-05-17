package com.hirehub.controller;

import com.hirehub.security.AuthenticatedUserDetails;
import com.hirehub.service.AnalyticsService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/hr/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    String dashboard(@AuthenticationPrincipal AuthenticatedUserDetails user,
                     @RequestParam(required = false) LocalDate from,
                     @RequestParam(required = false) LocalDate to,
                     Model model) {
        model.addAttribute("analytics", analyticsService.dashboard(user.companyId(), from, to));
        return "hr/analytics/dashboard";
    }

    @GetMapping("/export/csv")
    ResponseEntity<byte[]> export(@AuthenticationPrincipal AuthenticatedUserDetails user,
                                  @RequestParam(required = false) LocalDate from,
                                  @RequestParam(required = false) LocalDate to) {
        byte[] bytes = analyticsService.exportCsv(user.companyId(), from, to).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=hiring-analytics.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(bytes);
    }
}
