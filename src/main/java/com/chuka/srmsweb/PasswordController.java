package com.chuka.srmsweb;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PasswordController {

    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private PasswordEncoder passwordEncoder;

    @GetMapping("/change-password")
    public String form() {
        return "change_password";
    }

    @PostMapping("/change-password")
    public String change(@RequestParam String oldPassword,
                         @RequestParam String newPassword,
                         @RequestParam String confirmPassword,
                         Authentication auth,
                         Model model) {

        String username = auth.getName();

        // Check confirm
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "New passwords do not match.");
            return "change_password";
        }
        if (newPassword.length() < 4) {
            model.addAttribute("error", "New password must be at least 4 characters.");
            return "change_password";
        }

        // Fetch current hash
        String currentHash = jdbcTemplate.queryForObject(
                "SELECT password_hash FROM users WHERE username = ?",
                String.class, username);

        // Verify old password
        if (currentHash == null || !passwordEncoder.matches(oldPassword, currentHash)) {
            model.addAttribute("error", "Current password is incorrect.");
            return "change_password";
        }

        // Update
        String newHash = passwordEncoder.encode(newPassword);
        jdbcTemplate.update("UPDATE users SET password_hash = ? WHERE username = ?",
                newHash, username);

        model.addAttribute("success", "Password changed successfully.");
        return "change_password";
    }
}