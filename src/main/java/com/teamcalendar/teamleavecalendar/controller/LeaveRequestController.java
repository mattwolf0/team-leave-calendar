package com.teamcalendar.teamleavecalendar.controller;

import com.teamcalendar.teamleavecalendar.dto.LeaveRequestForm;
import com.teamcalendar.teamleavecalendar.model.LeaveStatus;
import com.teamcalendar.teamleavecalendar.model.TeamMember;
import com.teamcalendar.teamleavecalendar.service.LeaveRequestService;
import com.teamcalendar.teamleavecalendar.service.TeamMemberService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;
    private final TeamMemberService teamMemberService;

    public LeaveRequestController(LeaveRequestService leaveRequestService, TeamMemberService teamMemberService) {
        this.leaveRequestService = leaveRequestService;
        this.teamMemberService = teamMemberService;
    }

    @ModelAttribute("statuses")
    public LeaveStatus[] statuses() {
        return LeaveStatus.values();
    }

    @ModelAttribute("teamMembers")
    public List<TeamMember> teamMembers() {
        return teamMemberService.findAllOrdered();
    }

    @GetMapping("/leaves")
    public String listLeaveRequests(
            @RequestParam(required = false) Long teamMemberId,
            @RequestParam(required = false) LeaveStatus status,
            Model model
    ) {
        model.addAttribute("leaveRequests", leaveRequestService.findFiltered(teamMemberId, status));
        model.addAttribute("selectedTeamMemberId", teamMemberId);
        model.addAttribute("selectedStatus", status);
        return "leave-list";
    }

    @GetMapping("/leaves/new")
    public String newLeaveRequest(Model model) {
        model.addAttribute("leaveRequestForm", new LeaveRequestForm());
        return "leave-form";
    }

    @PostMapping("/leaves")
    public String createLeaveRequest(
            @Valid @ModelAttribute("leaveRequestForm") LeaveRequestForm form,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return "leave-form";
        }

        try {
            leaveRequestService.create(form);
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("leaveRequestForm", ex.getMessage());
            return "leave-form";
        }

        return "redirect:/leaves";
    }

    @PostMapping("/leaves/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam LeaveStatus status,
            RedirectAttributes redirectAttributes
    ) {
        try {
            leaveRequestService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("message", "Leave request status updated.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/leaves";
    }
}
