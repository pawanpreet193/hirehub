package com.hirehub.repository;

import com.hirehub.domain.entity.InterviewInterviewer;
import com.hirehub.domain.entity.InterviewInterviewerId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewInterviewerRepository extends JpaRepository<InterviewInterviewer, InterviewInterviewerId> {
}
