package com.jobportal.repository;

import com.jobportal.domain.Application;
import com.jobportal.domain.Job;
import com.jobportal.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByUser(User user);
    List<Application> findByJob(Job job);
    long countByJob(Job job);
    boolean existsByUserAndJob(User user, Job job);
}
