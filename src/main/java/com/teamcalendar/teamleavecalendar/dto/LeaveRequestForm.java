package com.teamcalendar.teamleavecalendar.dto;

import com.teamcalendar.teamleavecalendar.model.LeaveStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class LeaveRequestForm {

    @NotNull(message = "Please select a team member.")
    private Long teamMemberId;

    @NotNull(message = "Please choose a start date.")
    private LocalDate startDate;

    @NotNull(message = "Please choose an end date.")
    private LocalDate endDate;

    @NotBlank(message = "Please enter a reason.")
    @Size(min = 3, max = 255, message = "Reason must be between 3 and 255 characters.")
    private String reason;

    @NotNull(message = "Please select a status.")
    private LeaveStatus status = LeaveStatus.PENDING;

    public Long getTeamMemberId() {
        return teamMemberId;
    }

    public void setTeamMemberId(Long teamMemberId) {
        this.teamMemberId = teamMemberId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason == null ? null : reason.trim();
    }

    public LeaveStatus getStatus() {
        return status;
    }

    public void setStatus(LeaveStatus status) {
        this.status = status;
    }
}
