package ua.security.center.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class WebController {

    // Public pages
    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String register() {
        return "auth/register";
    }

    // User pages (protected by JS authentication)
    @GetMapping("/dashboard")
    public String dashboard() {
        return "user/dashboard";
    }

    @GetMapping("/profile")
    public String profile() {
        return "user/profile";
    }

    @GetMapping("/modules")
    public String modules() {
        return "user/modules";
    }

    @GetMapping("/modules/{id}")
    public String moduleDetail(@PathVariable String id) {
        return "user/module-detail";
    }

    @GetMapping("/checklists")
    public String checklists() {
        return "user/checklists";
    }

    @GetMapping("/quizzes")
    public String quizzes() {
        return "user/quizzes";
    }

    @GetMapping("/quizzes/{id}")
    public String quizDetail(@PathVariable String id) {
        return "user/quiz-detail";
    }

    // Admin pages
    @GetMapping("/admin")
    public String adminDashboard() {
        return "admin/dashboard";
    }

    @GetMapping("/admin/users")
    public String adminUsers() {
        return "admin/users";
    }

    @GetMapping("/admin/users/{id}")
    public String adminUserDetail(@PathVariable String id) {
        return "admin/user-detail";
    }
}
