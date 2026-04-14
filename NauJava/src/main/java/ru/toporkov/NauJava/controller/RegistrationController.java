package ru.toporkov.NauJava.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import ru.toporkov.NauJava.entity.User;
import ru.toporkov.NauJava.service.UserService;

@Controller
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/registration")
    public String registration(Model model) {
        model.addAttribute("user", new User());
        return "registration";
    }

    @PostMapping("/registration")
    public String addUser(User user, Model model) {
        try {
            userService.registerNewUser(user);
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("message", ex.getMessage());
            return "registration";
        }
    }
}