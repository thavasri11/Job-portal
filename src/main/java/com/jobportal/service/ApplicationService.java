package com.jobportal.service;

import com.jobportal.domain.Application;
import com.jobportal.domain.Job;
import com.jobportal.domain.User;

import java.util.List;
import java.util.Optional;

public interface ApplicationService {
    Application applyJob(User student, Job job);
    List<Application> findByUser(User user);
    boolean hasApplied(User student, Job job);
    long getCount();
}
