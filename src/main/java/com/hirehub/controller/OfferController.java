package com.hirehub.controller;

import com.hirehub.domain.enums.OfferStatus;
import com.hirehub.dto.offer.CreateOfferRequest;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.security.AuthenticatedUserDetails;
import com.hirehub.service.OfferService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class OfferController {

    private final OfferService offerService;
    private final ApplicationRepository applicationRepository;

    @GetMapping("/hr/offers")
    String list(@AuthenticationPrincipal AuthenticatedUserDetails user, @RequestParam(required = false) OfferStatus status, Model model) {
        model.addAttribute("offers", offerService.list(user.companyId(), status));
        model.addAttribute("statuses", OfferStatus.values());
        return "hr/offers/list";
    }

    @GetMapping("/hr/offers/create")
    String create(Model model) {
        model.addAttribute("applications", applicationRepository.findAll());
        model.addAttribute("offerRequest", null);
        return "hr/offers/create";
    }

    @PostMapping("/hr/offers")
    String create(@AuthenticationPrincipal AuthenticatedUserDetails user, @Valid CreateOfferRequest request, RedirectAttributes redirectAttributes) {
        var offer = offerService.createOffer(request, user.id());
        redirectAttributes.addFlashAttribute("success", "Offer draft created.");
        return "redirect:/hr/offers";
    }

    @PostMapping("/hr/offers/{id}/send")
    String send(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        offerService.sendOffer(id);
        redirectAttributes.addFlashAttribute("success", "Offer sent.");
        return "redirect:/hr/offers";
    }

    @PostMapping("/hr/offers/{id}/withdraw")
    String withdraw(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        offerService.withdraw(id);
        redirectAttributes.addFlashAttribute("success", "Offer withdrawn.");
        return "redirect:/hr/offers";
    }

    @GetMapping("/offers/{id}/download")
    @ResponseBody
    String download(@PathVariable UUID id) {
        return offerService.downloadUrl(id);
    }
}
