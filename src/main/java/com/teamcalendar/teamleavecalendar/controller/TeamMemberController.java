package com.teamcalendar.teamleavecalendar.controller;

import com.teamcalendar.teamleavecalendar.service.TeamMemberService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TeamMemberController {

    private final TeamMemberService teamMemberService;

    public TeamMemberController(TeamMemberService teamMemberService) {
        this.teamMemberService = teamMemberService;
    }

    @GetMapping("/team-members")
    public String listTeamMembers(Model model) {
        model.addAttribute("teamMembers", teamMemberService.findAllOrdered());
        return "team-members";
    }
}
