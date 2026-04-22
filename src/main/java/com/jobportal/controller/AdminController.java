package com.jobportal.controller;

import com.jobportal.domain.Job;
import com.jobportal.domain.Role;
import com.jobportal.domain.User;
import com.jobportal.repository.UserRepository;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private JobService jobService;
    
    @Autowired
    private ApplicationService applicationService;
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User admin = userService.findByEmail(authentication.getName()).orElseThrow();
        
        long totalUsers = userService.getCount();
        long totalJobs = jobService.getCount();
        long totalApplications = applicationService.getCount();
        
        model.addAttribute("adminName", admin.getName());
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalJobs", totalJobs);
        model.addAttribute("totalApplications", totalApplications);
        
        return "admin/dashboard";
    }

    @GetMapping("/manage-users")
    public String manageUsers(Model model) {
        List<User> students = userRepository.findByRole(Role.STUDENT);
        List<User> employers = userRepository.findByRole(Role.EMPLOYER);
        List<User> admins = userRepository.findByRole(Role.ADMIN);
        
        model.addAttribute("students", students);
        model.addAttribute("employers", employers);
        model.addAttribute("admins", admins);
        return "admin/manage-users";
    }

    @GetMapping("/delete-user/{id}")
    public String deleteUser(@PathVariable Long id, Authentication authentication) {
        User target = userService.findById(id);
        if (target.getRole() != Role.ADMIN) {
            userService.deleteUser(id);
        }
        return "redirect:/admin/manage-users?deleted";
    }

    @GetMapping("/manage-jobs")
    public String manageJobs(Model model) {
        model.addAttribute("jobs", jobService.findAllJobs());
        return "admin/manage-jobs";
    }

    @GetMapping("/delete-job/{id}")
    public String deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id);
        return "redirect:/admin/manage-jobs?deleted";
    }

    @GetMapping("/create-job")
    public String showCreateJobForm(Model model) {
        model.addAttribute("job", new Job());
        return "admin/create-job";
    }

    @PostMapping("/create-job")
    public String createJob(@ModelAttribute("job") Job job, Authentication authentication) {
        User admin = userService.findByEmail(authentication.getName()).orElseThrow();
        job.setEmployer(admin);
        jobService.saveJob(job);
        return "redirect:/admin/manage-jobs?created";
    }
}
