package com.example.travelmap.controller;

import com.example.travelmap.entity.TravelRecord;
import com.example.travelmap.entity.User;
import com.example.travelmap.service.TravelRecordService;
import com.example.travelmap.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;
import java.util.List;

@Controller
public class MainController {

    private final UserService userService;
    private final TravelRecordService travelRecordService;

    public MainController(UserService userService, TravelRecordService travelRecordService) {
        this.userService = userService;
        this.travelRecordService = travelRecordService;
    }

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/map")
    public String map(Authentication authentication, Model model) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username);
            List<TravelRecord> records = travelRecordService.getUserTravelRecords(user);

            // 修复：使用 Collections.emptyList() 替代 List.of()
            model.addAttribute("records", records != null ? records : Collections.emptyList());
            model.addAttribute("pageTitle", "我的足迹");
            return "map";
        } catch (Exception e) {
            // 如果出现异常，返回空列表
            model.addAttribute("records", Collections.emptyList());
            model.addAttribute("pageTitle", "我的足迹");
            return "map";
        }
    }
}