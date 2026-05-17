package com.hirehub.service;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.entity.Company;
import com.hirehub.domain.entity.JobPosting;
import com.hirehub.domain.entity.Offer;
import com.hirehub.domain.entity.User;
import com.hirehub.service.impl.OfferPdfServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OfferPdfServiceTest {

    private final OfferPdfService service = new OfferPdfServiceImpl();

    @Test
    void generateOfferLetterPdfProducesBytes() {
        Company company = Company.builder().name("Acme Talent Labs").build();
        User candidate = User.builder().fullName("Carlos Candidate").build();
        User hr = User.builder().fullName("Maya Manager").build();
        JobPosting job = JobPosting.builder().company(company).title("Backend Engineer").location("Remote").currency("USD").build();
        Application app = Application.builder().candidate(candidate).jobPosting(job).build();
        Offer offer = Offer.builder()
                .createdByUser(hr)
                .designation("Senior Backend Engineer")
                .department("Engineering")
                .joiningDate(LocalDate.now().plusDays(30))
                .validUntil(LocalDate.now().plusDays(7))
                .baseSalary(new BigDecimal("150000"))
                .build();

        byte[] pdf = service.generateOfferLetterPdf(offer, app, job, candidate);

        assertNotNull(pdf);
        assertTrue(pdf.length > 1000);
    }
}
