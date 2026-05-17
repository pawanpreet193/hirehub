package com.hirehub.mapper;

import com.hirehub.domain.entity.JobPosting;
import com.hirehub.dto.hr.JobPostingDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface JobPostingMapper {

    @Mapping(target = "applicationCount", expression = "java(jobPosting.getApplications() == null ? 0L : jobPosting.getApplications().size())")
    JobPostingDto toDto(JobPosting jobPosting);
}
