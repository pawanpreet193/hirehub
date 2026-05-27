package com.hirehub.mapper;

import com.hirehub.domain.entity.JobPosting;
import com.hirehub.domain.enums.ExperienceLevel;
import com.hirehub.domain.enums.JobPostingStatus;
import com.hirehub.domain.enums.JobType;
import com.hirehub.dto.hr.JobPostingDto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-23T17:09:43+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 22.0.1 (Oracle Corporation)"
)
@Component
public class JobPostingMapperImpl implements JobPostingMapper {

    @Override
    public JobPostingDto toDto(JobPosting jobPosting) {
        if ( jobPosting == null ) {
            return null;
        }

        UUID id = null;
        String title = null;
        String department = null;
        String location = null;
        JobType jobType = null;
        ExperienceLevel experienceLevel = null;
        BigDecimal salaryMin = null;
        BigDecimal salaryMax = null;
        String currency = null;
        JobPostingStatus status = null;
        List<String> skillsRequired = null;
        Instant postedAt = null;
        Instant closesAt = null;
        boolean remote = false;

        id = jobPosting.getId();
        title = jobPosting.getTitle();
        department = jobPosting.getDepartment();
        location = jobPosting.getLocation();
        jobType = jobPosting.getJobType();
        experienceLevel = jobPosting.getExperienceLevel();
        salaryMin = jobPosting.getSalaryMin();
        salaryMax = jobPosting.getSalaryMax();
        currency = jobPosting.getCurrency();
        status = jobPosting.getStatus();
        List<String> list = jobPosting.getSkillsRequired();
        if ( list != null ) {
            skillsRequired = new ArrayList<String>( list );
        }
        postedAt = jobPosting.getPostedAt();
        closesAt = jobPosting.getClosesAt();
        remote = jobPosting.isRemote();

        long applicationCount = jobPosting.getApplications() == null ? 0L : jobPosting.getApplications().size();

        JobPostingDto jobPostingDto = new JobPostingDto( id, title, department, location, jobType, experienceLevel, salaryMin, salaryMax, currency, status, skillsRequired, applicationCount, postedAt, closesAt, remote );

        return jobPostingDto;
    }
}
