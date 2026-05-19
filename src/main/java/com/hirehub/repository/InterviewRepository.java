package com.hirehub.repository;

import com.hirehub.domain.entity.Interview;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InterviewRepository extends JpaRepository<Interview, UUID> {
    List<Interview> findByApplicationId(UUID applicationId);
    List<Interview> findByScheduledAtBetween(Instant start, Instant end);
    long countByScheduledByIdAndScheduledAtBetween(UUID scheduledById, Instant start, Instant end);

    @Query("""
            select distinct i
            from Interview i
            join fetch i.application a
            join fetch a.candidate
            join fetch a.jobPosting jp
            where jp.company.id = :companyId
            order by i.scheduledAt desc
            """)
    List<Interview> findForCompany(@Param("companyId") UUID companyId);

    @Query("""
            select distinct i
            from Interview i
            join i.interviewers ii
            where ii.user.id = :interviewerId
              and i.scheduledAt between :start and :end
            order by i.scheduledAt
            """)
    List<Interview> findAvailability(@Param("interviewerId") UUID interviewerId, @Param("start") Instant start, @Param("end") Instant end);

    @Query("""
            select distinct i
            from Interview i
            join fetch i.application a
            join fetch a.jobPosting
            left join fetch i.interviewers ii
            left join fetch ii.user
            where a.candidate.id = :candidateId
            order by i.scheduledAt desc
            """)
    List<Interview> findForCandidate(@Param("candidateId") UUID candidateId);

    @Query("""
            select distinct i
            from Interview i
            join i.interviewers ii
            join fetch i.application a
            join fetch a.candidate
            join fetch a.jobPosting
            where ii.user.id = :interviewerId
            order by i.scheduledAt desc
            """)
    List<Interview> findAssignedToInterviewer(@Param("interviewerId") UUID interviewerId);

    @Query("""
            select i
            from Interview i
            join fetch i.application a
            join fetch a.candidate
            join fetch a.jobPosting
            where i.id = :id
            """)
    java.util.Optional<Interview> findDetailById(@Param("id") UUID id);
}
