package com.jobportal.controller;

import com.jobportal.domain.Application;
import com.jobportal.domain.Job;
import com.jobportal.domain.User;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private UserService userService;

    @Autowired
    private JobService jobService;
    
    @Autowired
    private ApplicationService applicationService;

    // Use a local directory for simplicity in testing
    private static final String UPLOAD_DIR = "uploads/";

    private User getAuthenticatedStudent(Authentication authentication) {
        return userService.findByEmail(authentication.getName()).orElseThrow();
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User student = getAuthenticatedStudent(authentication);
        List<Application> applications = applicationService.findByUser(student);
        
        model.addAttribute("applications", applications);
        model.addAttribute("studentName", student.getName());
        model.addAttribute("totalApplied", applications.size());
        model.addAttribute("shortlisted", applications.stream().filter(a -> a.getStatus().name().equals("SHORTLISTED")).count());
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        User student = getAuthenticatedStudent(authentication);
        model.addAttribute("student", student);
        return "student/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute("student") User updatedInfo, Authentication authentication) {
        User student = getAuthenticatedStudent(authentication);
        student.setSkills(updatedInfo.getSkills());
        student.setExperience(updatedInfo.getExperience());
        userService.updateUser(student);
        return "redirect:/student/profile?success";
    }

    @PostMapping("/upload-resume")
    public String uploadResume(@RequestParam("file") MultipartFile file, Authentication authentication) {
        if (file.isEmpty()) {
            return "redirect:/student/profile?error=empty";
        }

        try {
            User student = getAuthenticatedStudent(authentication);
            Path uploadPath = Paths.get(UPLOAD_DIR);
            
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            String originalFileName = file.getOriginalFilename();
            String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + extension;
            
            Path path = Paths.get(UPLOAD_DIR + fileName);
            Files.write(path, file.getBytes());
            
            student.setResumeFileName(fileName);
            userService.updateUser(student);
            
            return "redirect:/student/profile?success";
        } catch (IOException e) {
            e.printStackTrace();
            return "redirect:/student/profile?error=upload";
        }
    }

    @GetMapping("/jobs")
    public String jobListings(@RequestParam(required = false) String location,
                              @RequestParam(required = false) String skills,
                              Model model) {
        List<Job> jobs;
        if ((location != null && !location.isEmpty()) || (skills != null && !skills.isEmpty())) {
            jobs = jobService.searchJobs(location, skills);
        } else {
            jobs = jobService.findAllJobs();
        }
        
        model.addAttribute("jobs", jobs);
        model.addAttribute("location", location);
        model.addAttribute("skills", skills);
        return "student/jobs";
    }

    @GetMapping("/job/{id}")
    public String jobDetails(@PathVariable Long id, Authentication authentication, Model model) {
        Job job = jobService.findJobById(id).orElseThrow();
        User student = getAuthenticatedStudent(authentication);
        
        boolean hasApplied = applicationService.hasApplied(student, job);
        
        model.addAttribute("job", job);
        model.addAttribute("hasApplied", hasApplied);
        return "student/job-details";
    }
    
    @PostMapping("/job/{id}/apply")
    public String applyJob(@PathVariable Long id, Authentication authentication) {
        Job job = jobService.findJobById(id).orElseThrow();
        User student = getAuthenticatedStudent(authentication);
        
        applicationService.applyJob(student, job);
        return "redirect:/student/job/" + id + "?applied";
    }
    
    @GetMapping("/applications")
    public String myApplications(Authentication authentication, Model model) {
        User student = getAuthenticatedStudent(authentication);
        List<Application> applications = applicationService.findByUser(student);
        model.addAttribute("applications", applications);
        return "student/applications";
    }
}
