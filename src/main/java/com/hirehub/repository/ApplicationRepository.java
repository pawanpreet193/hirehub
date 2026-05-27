package com.hirehub.repository;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.enums.ApplicationStage;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApplicationRepository extends JpaRepository<Application, UUID> {
    List<Application> findByJobPostingIdAndCurrentStage(UUID jobPostingId, ApplicationStage currentStage);
    boolean existsByJobPostingIdAndCandidateId(UUID jobPostingId, UUID candidateId);
    List<Application> findByCandidateIdOrderByCreatedAtDesc(UUID candidateId);
    List<Application> findByRecruiterIdOrderByCreatedAtDesc(UUID recruiterId);
    long countByJobPostingHiringManagerId(UUID hiringManagerId);
    long countByRecruiterId(UUID recruiterId);
    long countByJobPostingCompanyIdAndCreatedAtBetween(UUID companyId, Instant start, Instant end);

    @Query("select a.currentStage, count(a) from Application a where a.jobPosting.company.id = :companyId group by a.currentStage")
    List<Object[]> countByStageForCompany(@Param("companyId") UUID companyId);

    long countByJobPostingCompanyIdAndCurrentStage(UUID companyId, ApplicationStage stage);

    @Query("""
            select a
            from Application a
            join fetch a.candidate c
            join fetch a.jobPosting jp
            left join fetch a.recruiter r
            where jp.company.id = :companyId
              and (:jobId is null or jp.id = :jobId)
              and (:stage is null or a.currentStage = :stage)
              and (:recruiterId is null or r.id = :recruiterId)
              and a.createdAt >= :from
              and a.createdAt <= :to
            order by a.createdAt desc
            """)
    List<Application> searchForHr(@Param("companyId") UUID companyId,
                                  @Param("jobId") UUID jobId,
                                  @Param("stage") ApplicationStage stage,
                                  @Param("recruiterId") UUID recruiterId,
                                  @Param("from") Instant from,
                                  @Param("to") Instant to);

    @Query("""
            select a
            from Application a
            join fetch a.candidate c
            join fetch a.jobPosting jp
            left join fetch a.recruiter r
            where jp.company.id = :companyId
            order by a.createdAt desc
            """)
    List<Application> findForCompany(@Param("companyId") UUID companyId);

    @Query("""
            select a
            from Application a
            join fetch a.candidate c
            join fetch a.jobPosting jp
            left join fetch a.recruiter r
            where jp.hiringManager.id = :hiringManagerId
            order by a.createdAt desc
            """)
    List<Application> findForHiringManager(@Param("hiringManagerId") UUID hiringManagerId);

    @Query("""
            select a
            from Application a
            join fetch a.candidate c
            join fetch a.jobPosting jp
            where jp.company.id = :companyId
              and a.id <> :applicationId
              and (lower(c.email) = lower(:email) or (:phone is not null and c.phone = :phone))
            order by a.createdAt desc
            """)
    List<Application> findPotentialDuplicates(@Param("companyId") UUID companyId,
                                              @Param("applicationId") UUID applicationId,
                                              @Param("email") String email,
                                              @Param("phone") String phone);

    @Query("""
            select a
            from Application a
            join fetch a.candidate c
            join fetch a.jobPosting jp
            where (:recruiterId is null or a.recruiter.id = :recruiterId)
              and (lower(c.fullName) like lower(concat('%', :q, '%'))
                   or lower(c.email) like lower(concat('%', :q, '%')))
            order by c.fullName asc
            """)
    List<Application> searchRecruiterCandidates(@Param("recruiterId") UUID recruiterId, @Param("q") String q);
}
