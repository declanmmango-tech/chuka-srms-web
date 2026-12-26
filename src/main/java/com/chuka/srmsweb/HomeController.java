package com.chuka.srmsweb;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.chuka.srmsweb.CustomUserDetailsService.SrmsUserDetails;

@Controller
public class HomeController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/home")
    public String home(Model model, Authentication auth) {
        SrmsUserDetails user = (SrmsUserDetails) auth.getPrincipal();
        model.addAttribute("username", user.getUsername());
        model.addAttribute("role", user.getRole());
        model.addAttribute("linkedStudentId", user.getLinkedStudentId());
        return "home";
    }
}