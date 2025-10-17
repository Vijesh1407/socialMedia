package com.example.socialMedia.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.socialMedia.dto.UserLoginDto;
import com.example.socialMedia.dto.UserRegistrationDto;
import com.example.socialMedia.model.User;
import com.example.socialMedia.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String redirectToLogin() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginPage(Model model, HttpSession session) {
        if (session.getAttribute("userId") != null) {
            return "redirect:/home";
        }
        model.addAttribute("loginDto", new UserLoginDto());
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute UserLoginDto loginDto,
                       HttpSession session,
                       Model model) {
        Optional<User> user = userService.login(loginDto.getUsername(), loginDto.getPassword());

        if (user.isPresent()) {
            session.setAttribute("userId", user.get().getId());
            session.setAttribute("username", user.get().getUsername());
            return "redirect:/home";
        } else {
            model.addAttribute("error", "Invalid username or password");
            model.addAttribute("loginDto", new UserLoginDto());
            return "login";
        }
    }

    @GetMapping("/signup")
    public String showSignupPage(Model model, HttpSession session) {
        if (session.getAttribute("userId") != null) {
            return "redirect:/home";
        }
        model.addAttribute("registrationDto", new UserRegistrationDto());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@ModelAttribute UserRegistrationDto registrationDto,
                        HttpSession session,
                        Model model) {
        try {
            if (!registrationDto.getPassword().equals(registrationDto.getConfirmPassword())) {
                model.addAttribute("error", "Passwords do not match");
                model.addAttribute("registrationDto", new UserRegistrationDto());
                return "signup";
            }

            User user = userService.registerUser(registrationDto);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            return "redirect:/home";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("registrationDto", new UserRegistrationDto());
            return "signup";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}