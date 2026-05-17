package com.hirehub.service;

import com.hirehub.domain.entity.Offer;
import com.hirehub.domain.enums.OfferStatus;
import com.hirehub.dto.offer.CreateOfferRequest;
import java.util.List;
import java.util.UUID;

public interface OfferService {
    Offer createOffer(CreateOfferRequest request, UUID createdBy);
    Offer sendOffer(UUID offerId);
    void withdraw(UUID offerId);
    void processResponse(UUID offerId, boolean accepted, String candidateNotes);
    List<Offer> list(UUID companyId, OfferStatus status);
    String downloadUrl(UUID offerId);
}
