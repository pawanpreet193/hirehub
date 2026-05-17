package com.hirehub.controller;

import com.hirehub.security.AuthenticatedUserDetails;
import com.hirehub.service.NotificationService;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    String page(@AuthenticationPrincipal AuthenticatedUserDetails user,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "20") int size,
                Model model) {
        model.addAttribute("notifications", notificationService.getNotifications(user.id(), PageRequest.of(page, size)));
        return "notifications/list";
    }

    @GetMapping(params = "size")
    @ResponseBody
    Object json(@AuthenticationPrincipal AuthenticatedUserDetails user,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "10") int size) {
        return notificationService.getNotifications(user.id(), PageRequest.of(page, size));
    }

    @PostMapping("/{id}/read")
    @ResponseBody
    Map<String, Object> read(@AuthenticationPrincipal AuthenticatedUserDetails user, @PathVariable UUID id) {
        notificationService.markAsRead(id, user.id());
        return Map.of("ok", true);
    }

    @PostMapping("/read-all")
    @ResponseBody
    Map<String, Object> readAll(@AuthenticationPrincipal AuthenticatedUserDetails user) {
        notificationService.markAllAsRead(user.id());
        return Map.of("ok", true);
    }

    @GetMapping("/unread-count")
    @ResponseBody
    Map<String, Long> unread(@AuthenticationPrincipal AuthenticatedUserDetails user) {
        return Map.of("count", notificationService.getUnreadCount(user.id()));
    }
}
