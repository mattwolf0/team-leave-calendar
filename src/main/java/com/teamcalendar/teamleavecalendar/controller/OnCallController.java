package com.teamcalendar.teamleavecalendar.controller;

import com.teamcalendar.teamleavecalendar.service.OnCallService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class OnCallController {

    private final OnCallService onCallService;

    public OnCallController(OnCallService onCallService) {
        this.onCallService = onCallService;
    }

    @GetMapping("/on-call")
    public String onCallSchedule(Model model) {
        model.addAttribute("weeks", onCallService.getUpcomingSchedule());
        return "on-call";
    }
}
