package com.example.travelmap.controller;

import com.example.travelmap.entity.User;
import com.example.travelmap.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/profile")
    public String showProfile(Authentication authentication, Model model) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username);
            model.addAttribute("user", user);
            model.addAttribute("pageTitle", "个人资料");
            return "profile";
        } catch (Exception e) {
            return "redirect:/map?error=profile_load_failed";
        }
    }

    @PostMapping("/profile/update")
    public String updateProfile(Authentication authentication,
                                @RequestParam String email,
                                @RequestParam(required = false) String currentPassword,
                                @RequestParam(required = false) String newPassword,
                                Model model) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username);

            // 更新邮箱
            if (email != null && !email.trim().isEmpty()) {
                user.setEmail(email);
            }

            // 更新密码（如果提供了当前密码和新密码）
            if (currentPassword != null && !currentPassword.trim().isEmpty() &&
                    newPassword != null && !newPassword.trim().isEmpty()) {

                // 验证当前密码
                if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                    model.addAttribute("error", "当前密码错误");
                    model.addAttribute("user", user);
                    model.addAttribute("pageTitle", "个人资料");
                    return "profile";
                }

                // 更新密码
                user.setPassword(passwordEncoder.encode(newPassword));
            }

            userService.updateUser(user);
            model.addAttribute("success", true);
            model.addAttribute("user", user);
            model.addAttribute("pageTitle", "个人资料");
            return "profile";

        } catch (Exception e) {
            model.addAttribute("error", "更新失败: " + e.getMessage());
            return "profile";
        }
    }
}