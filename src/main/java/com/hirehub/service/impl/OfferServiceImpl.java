package com.hirehub.service.impl;

import com.hirehub.domain.entity.Offer;
import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.domain.enums.OfferStatus;
import com.hirehub.dto.offer.CreateOfferRequest;
import com.hirehub.exception.ResourceNotFoundException;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.OfferRepository;
import com.hirehub.repository.UserRepository;
import com.hirehub.service.EmailService;
import com.hirehub.service.OfferPdfService;
import com.hirehub.service.OfferService;
import com.hirehub.service.S3Service;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OfferServiceImpl implements OfferService {

    private final OfferRepository offerRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final OfferPdfService offerPdfService;
    private final S3Service s3Service;
    private final EmailService emailService;

    @Override
    @Transactional
    public Offer createOffer(CreateOfferRequest request, UUID createdBy) {
        var application = applicationRepository.findById(request.applicationId()).orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        var user = userRepository.findById(createdBy).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Offer offer = Offer.builder()
                .application(application)
                .createdByUser(user)
                .designation(request.designation())
                .department(request.department())
                .joiningDate(request.joiningDate())
                .baseSalary(request.baseSalary())
                .bonus(request.bonus())
                .equity(request.equity())
                .status(OfferStatus.DRAFT)
                .validUntil(LocalDate.now().plusDays(7))
                .build();
        return offerRepository.save(offer);
    }

    @Override
    @Transactional
    public Offer sendOffer(UUID offerId) {
        Offer offer = offerRepository.findById(offerId).orElseThrow(() -> new ResourceNotFoundException("Offer not found"));
        var application = offer.getApplication();
        offer.setValidUntil(LocalDate.now().plusDays(7));
        byte[] pdf = offerPdfService.generateOfferLetterPdf(offer, application, application.getJobPosting(), application.getCandidate());
        String key = "offers/" + application.getJobPosting().getCompany().getId() + "/" + application.getId() + "/" + System.currentTimeMillis() + "_offer_letter.pdf";
        offer.setOfferLetterS3Key(s3Service.uploadBytes(pdf, key, "application/pdf"));
        offer.setStatus(OfferStatus.SENT);
        offer.setSentAt(Instant.now());
        application.setCurrentStage(ApplicationStage.OFFER_GENERATED);
        applicationRepository.save(application);
        Offer saved = offerRepository.save(offer);
        emailService.sendOfferEmail(saved, application.getCandidate());
        return saved;
    }

    @Override
    @Transactional
    public void withdraw(UUID offerId) {
        Offer offer = offerRepository.findById(offerId).orElseThrow(() -> new ResourceNotFoundException("Offer not found"));
        offer.setStatus(OfferStatus.WITHDRAWN);
        offerRepository.save(offer);
    }

    @Override
    @Transactional
    public void processResponse(UUID offerId, boolean accepted, String candidateNotes) {
        Offer offer = offerRepository.findById(offerId).orElseThrow(() -> new ResourceNotFoundException("Offer not found"));
        offer.setStatus(accepted ? OfferStatus.ACCEPTED : OfferStatus.DECLINED);
        offer.setCandidateNotes(candidateNotes);
        offer.setRespondedAt(Instant.now());
        offer.getApplication().setCurrentStage(accepted ? ApplicationStage.OFFER_ACCEPTED : ApplicationStage.OFFER_REJECTED);
        offerRepository.save(offer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Offer> list(UUID companyId, OfferStatus status) {
        return offerRepository.findForCompany(companyId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public String downloadUrl(UUID offerId) {
        Offer offer = offerRepository.findById(offerId).orElseThrow(() -> new ResourceNotFoundException("Offer not found"));
        return s3Service.generatePresignedUrl(offer.getOfferLetterS3Key());
    }
}
