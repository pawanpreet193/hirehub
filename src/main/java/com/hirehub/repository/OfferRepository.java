package com.hirehub.repository;

import com.hirehub.domain.entity.Offer;
import com.hirehub.domain.enums.OfferStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OfferRepository extends JpaRepository<Offer, UUID> {
    Optional<Offer> findByApplicationId(UUID applicationId);
    List<Offer> findByStatus(OfferStatus status);
    long countByApplicationJobPostingCompanyIdAndStatus(UUID companyId, OfferStatus status);
    long countByApplicationRecruiterIdAndStatus(UUID recruiterId, OfferStatus status);
    long countByApplicationCandidateIdAndStatus(UUID candidateId, OfferStatus status);

    @Query("""
            select o
            from Offer o
            join fetch o.application a
            join fetch a.candidate
            join fetch a.jobPosting jp
            where jp.company.id = :companyId
              and (:status is null or o.status = :status)
            order by o.createdAt desc
            """)
    List<Offer> findForCompany(@Param("companyId") UUID companyId, @Param("status") OfferStatus status);
}
