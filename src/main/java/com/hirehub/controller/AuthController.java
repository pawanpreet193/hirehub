package com.hirehub.controller;

import com.hirehub.dto.auth.LoginRequest;
import com.hirehub.dto.auth.PasswordResetRequest;
import com.hirehub.dto.auth.RegisterCandidateRequest;
import com.hirehub.dto.auth.ResetPasswordRequest;
import com.hirehub.security.JwtAuthenticationFilter;
import com.hirehub.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/login")
    String login(Model model) {
        model.addAttribute("loginRequest", new LoginRequest("", "", false));
        return "auth/login";
    }

    @PostMapping("/login")
    String login(@Valid @ModelAttribute LoginRequest request,
                 BindingResult bindingResult,
                 HttpServletResponse response,
                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Enter a valid email and password.");
            return "redirect:/auth/login";
        }
        try {
            var result = authService.login(request);
            ResponseCookie cookie = ResponseCookie.from(JwtAuthenticationFilter.COOKIE_NAME, result.token())
                    .httpOnly(true)
                    .secure(false)
                    .sameSite("Lax")
                    .path("/")
                    .maxAge(result.maxAge())
                    .build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            return "redirect:" + result.landingPath();
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", "Invalid email or password.");
            return "redirect:/auth/login";
        }
    }

    @PostMapping("/logout")
    String logout(HttpServletRequest request, HttpServletResponse response) {
        resolveToken(request);
        authService.logout(resolveToken(request));
        ResponseCookie cookie = ResponseCookie.from(JwtAuthenticationFilter.COOKIE_NAME, "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return "redirect:/auth/login?logout";
    }

    @GetMapping("/register")
    String register(Model model) {
        model.addAttribute("registerRequest", new RegisterCandidateRequest("", "", "", "", ""));
        return "auth/register";
    }

    @PostMapping("/register")
    String register(@Valid @ModelAttribute("registerRequest") RegisterCandidateRequest request,
                    BindingResult bindingResult,
                    RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        try {
            authService.registerCandidate(request);
            redirectAttributes.addFlashAttribute("success", "Your candidate account is ready. Sign in to continue.");
            return "redirect:/auth/login";
        } catch (RuntimeException ex) {
            bindingResult.reject("registration.failed", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/forgot-password")
    String forgotPassword(Model model) {
        model.addAttribute("passwordResetRequest", new PasswordResetRequest(""));
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    String forgotPassword(@Valid @ModelAttribute PasswordResetRequest request, RedirectAttributes redirectAttributes) {
        authService.initiatePasswordReset(request.email());
        redirectAttributes.addFlashAttribute("success", "If an account exists, reset instructions have been queued.");
        return "redirect:/auth/login";
    }

    @GetMapping("/reset-password")
    String resetPassword(Model model) {
        model.addAttribute("resetPasswordRequest", new ResetPasswordRequest("", "", ""));
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    String resetPassword(@Valid @ModelAttribute ResetPasswordRequest request,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/reset-password";
        }
        authService.resetPassword(request);
        redirectAttributes.addFlashAttribute("success", "Password updated. Please sign in.");
        return "redirect:/auth/login";
    }

    private String resolveToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        return Arrays.stream(cookies)
                .filter(cookie -> JwtAuthenticationFilter.COOKIE_NAME.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }
}
