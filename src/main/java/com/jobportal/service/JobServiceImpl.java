package com.jobportal.service;

import com.jobportal.domain.Job;
import com.jobportal.domain.User;
import com.jobportal.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class JobServiceImpl implements JobService {

    @Autowired
    private JobRepository jobRepository;

    @Override
    public Job saveJob(Job job) {
        if(job.getPostedDate() == null) {
            job.setPostedDate(LocalDateTime.now());
        }
        return jobRepository.save(job);
    }

    @Override
    public List<Job> findAllJobs() {
        return jobRepository.findAll();
    }

    @Override
    public List<Job> findJobsByEmployer(User employer) {
        return jobRepository.findByEmployer(employer);
    }

    @Override
    public Optional<Job> findJobById(Long id) {
        return jobRepository.findById(id);
    }

    @Override
    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }
    
    @Override
    public List<Job> searchJobs(String location, String skills) {
        return jobRepository.searchJobs(location, skills);
    }

    @Override
    public long getCount() {
        return jobRepository.count();
    }
}
