package com.hirehub.service;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.entity.JobPosting;
import com.hirehub.domain.entity.Offer;
import com.hirehub.domain.entity.User;

public interface OfferPdfService {
    byte[] generateOfferLetterPdf(Offer offer, Application application, JobPosting job, User candidate);
}
