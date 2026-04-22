package com.jobportal.service;

import com.jobportal.domain.Application;
import com.jobportal.domain.ApplicationStatus;
import com.jobportal.domain.Job;
import com.jobportal.domain.User;
import com.jobportal.repository.ApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationServiceImpl implements ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Override
    public Application applyJob(User student, Job job) {
        if(hasApplied(student, job)) {
            throw new RuntimeException("Already applied to this job.");
        }
        Application application = Application.builder()
                .user(student)
                .job(job)
                .status(ApplicationStatus.APPLIED)
                .appliedDate(LocalDateTime.now())
                .build();
        return applicationRepository.save(application);
    }

    @Override
    public List<Application> findByUser(User user) {
        return applicationRepository.findByUser(user);
    }

    @Override
    public boolean hasApplied(User student, Job job) {
        return applicationRepository.existsByUserAndJob(student, job);
    }
    
    @Override
    public long getCount() {
        return applicationRepository.count();
    }
}
