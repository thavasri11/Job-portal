package com.jobportal.controller;

import com.jobportal.domain.Role;
import com.jobportal.dto.UserRegistrationDto;
import com.jobportal.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUserAccount(@ModelAttribute("user") @Valid UserRegistrationDto registrationDto,
                                      BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        
        if (userService.findByEmail(registrationDto.getEmail()).isPresent()){
            result.rejectValue("email", null, "There is already an account registered with that email");
            return "auth/register";
        }
        
        if(registrationDto.getRole() == Role.ADMIN) {
             result.rejectValue("role", null, "Cannot register as ADMIN");
             return "auth/register";
        }

        userService.saveUser(registrationDto);
        return "redirect:/register?success";
    }
}
