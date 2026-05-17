package com.hirehub.service.impl;

import com.hirehub.domain.enums.OfferStatus;
import com.hirehub.repository.OfferRepository;
import com.hirehub.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchedulerService {

    private final OfferRepository offerRepository;
    private final EmailService emailService;

    @Scheduled(cron = "0 0 9 * * ?")
    public void sendDailyInterviewReminders() {
        log.info("Daily interview reminder job started");
    }

    @Scheduled(cron = "0 0 8 * * ?")
    @Transactional
    public void checkExpiredOffers() {
        offerRepository.findByStatus(OfferStatus.SENT).stream()
                .filter(offer -> offer.getValidUntil() != null && offer.getValidUntil().isBefore(java.time.LocalDate.now()))
                .forEach(offer -> {
                    offer.setStatus(OfferStatus.EXPIRED);
                    offerRepository.save(offer);
                    log.info("Offer {} expired", offer.getId());
                });
    }
}
