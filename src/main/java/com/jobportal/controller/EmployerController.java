package com.jobportal.controller;

import com.jobportal.domain.Application;
import com.jobportal.domain.ApplicationStatus;
import com.jobportal.domain.Job;
import com.jobportal.domain.User;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/employer")
public class EmployerController {

    @Autowired
    private UserService userService;

    @Autowired
    private JobService jobService;
    
    @Autowired
    private ApplicationRepository applicationRepository;

    private User getAuthenticatedEmployer(Authentication authentication) {
        return userService.findByEmail(authentication.getName()).orElseThrow();
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User employer = getAuthenticatedEmployer(authentication);
        List<Job> jobs = jobService.findJobsByEmployer(employer);
        
        long totalJobs = jobs.size();
        long totalApplicants = jobs.stream()
                .mapToLong(j -> applicationRepository.countByJob(j))
                .sum();
                
        model.addAttribute("totalJobs", totalJobs);
        model.addAttribute("totalApplicants", totalApplicants);
        model.addAttribute("employerName", employer.getName());
        return "employer/dashboard";
    }

    @GetMapping("/post-job")
    public String showPostJobForm(Model model) {
        model.addAttribute("job", new Job());
        return "employer/post-job";
    }

    @PostMapping("/post-job")
    public String postJob(@ModelAttribute("job") Job job, Authentication authentication) {
        User employer = getAuthenticatedEmployer(authentication);
        job.setEmployer(employer);
        jobService.saveJob(job);
        return "redirect:/employer/manage-jobs?success";
    }

    @GetMapping("/manage-jobs")
    public String manageJobs(Authentication authentication, Model model) {
        User employer = getAuthenticatedEmployer(authentication);
        model.addAttribute("jobs", jobService.findJobsByEmployer(employer));
        return "employer/manage-jobs";
    }

    @GetMapping("/delete-job/{id}")
    public String deleteJob(@PathVariable Long id, Authentication authentication) {
        User employer = getAuthenticatedEmployer(authentication);
        Job job = jobService.findJobById(id).orElseThrow();
        if (job.getEmployer().getId().equals(employer.getId())) {
            jobService.deleteJob(id);
        }
        return "redirect:/employer/manage-jobs?deleted";
    }
    
    @GetMapping("/job/{id}/applicants")
    public String viewApplicants(@PathVariable Long id, Authentication authentication, Model model) {
        User employer = getAuthenticatedEmployer(authentication);
        Job job = jobService.findJobById(id).orElseThrow();
        
        if (!job.getEmployer().getId().equals(employer.getId())) {
            return "redirect:/employer/manage-jobs";
        }
        
        List<Application> applications = applicationRepository.findByJob(job);
        model.addAttribute("job", job);
        model.addAttribute("applications", applications);
        return "employer/applicants";
    }
    
    @PostMapping("/application/{id}/status")
    public String updateApplicationStatus(@PathVariable Long id, @RequestParam("status") ApplicationStatus status, Authentication authentication) {
        Application application = applicationRepository.findById(id).orElseThrow();
        User employer = getAuthenticatedEmployer(authentication);
        
        if (application.getJob().getEmployer().getId().equals(employer.getId())) {
            application.setStatus(status);
            applicationRepository.save(application);
        }
        
        return "redirect:/employer/job/" + application.getJob().getId() + "/applicants";
    }
}
