package com.jobportal.service;

import com.jobportal.domain.Job;
import com.jobportal.domain.User;

import java.util.List;
import java.util.Optional;

public interface JobService {
    Job saveJob(Job job);
    List<Job> findAllJobs();
    List<Job> findJobsByEmployer(User employer);
    Optional<Job> findJobById(Long id);
    void deleteJob(Long id);
    List<Job> searchJobs(String location, String skills);
    long getCount();
}
