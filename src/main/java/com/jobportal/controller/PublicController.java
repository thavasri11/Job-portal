package com.jobportal.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PublicController {

    @GetMapping("/")
    public String home() {
        return "common/home";
    }

    @GetMapping("/home")
    public String homeAlias() {
        return "common/home";
    }
    
    @GetMapping("/about")
    public String about() {
        return "common/about";
    }
    
    @GetMapping("/contact")
    public String contact() {
        return "common/contact";
    }
}
