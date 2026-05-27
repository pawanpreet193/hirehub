package com.hirehub.repository;

import com.hirehub.domain.entity.JobPosting;
import com.hirehub.domain.enums.JobPostingStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobPostingRepository extends JpaRepository<JobPosting, UUID> {
    Page<JobPosting> findByCompanyIdAndStatus(UUID companyId, JobPostingStatus status, Pageable pageable);
    long countByCompanyIdAndStatus(UUID companyId, JobPostingStatus status);
    long countByHiringManagerId(UUID hiringManagerId);
    List<JobPosting> findByHiringManagerIdOrderByCreatedAtDesc(UUID hiringManagerId);

    @Query("""
            select jp
            from JobPosting jp
            where jp.company.id = :companyId
              and (:status is null or jp.status = :status)
              and (:department is null or lower(jp.department) like concat('%', lower(cast(:department as string)), '%'))
              and (:location is null or lower(jp.location) like concat('%', lower(cast(:location as string)), '%'))
            order by jp.createdAt desc
            """)
    Page<JobPosting> searchForHr(@Param("companyId") UUID companyId,
                                 @Param("status") JobPostingStatus status,
                                 @Param("department") String department,
                                 @Param("location") String location,
                                 Pageable pageable);

    @Query("""
        select jp
        from JobPosting jp
        where jp.status = 'ACTIVE'
          and (
                :q is null
                or lower(jp.title) like concat('%', lower(cast(:q as string)), '%')
                or lower(jp.description) like concat('%', lower(cast(:q as string)), '%')
              )
        order by jp.postedAt desc nulls last
        """)
    List<JobPosting> browseActive(@Param("q") String q);
}
