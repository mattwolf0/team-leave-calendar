package com.teamcalendar.teamleavecalendar.service;

import com.teamcalendar.teamleavecalendar.dto.LeaveRequestForm;
import com.teamcalendar.teamleavecalendar.model.LeaveRequest;
import com.teamcalendar.teamleavecalendar.model.LeaveStatus;
import com.teamcalendar.teamleavecalendar.model.TeamMember;
import com.teamcalendar.teamleavecalendar.repository.LeaveRequestRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final TeamMemberService teamMemberService;

    public LeaveRequestService(LeaveRequestRepository leaveRequestRepository, TeamMemberService teamMemberService) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.teamMemberService = teamMemberService;
    }

    public List<LeaveRequest> findAllOrdered() {
        return leaveRequestRepository.findAllByOrderByStartDateAsc();
    }

    public List<LeaveRequest> findFiltered(Long teamMemberId, LeaveStatus status) {
        if (teamMemberId != null && status != null) {
            return leaveRequestRepository.findByTeamMemberIdAndStatusOrderByStartDateAsc(teamMemberId, status);
        }
        if (teamMemberId != null) {
            return leaveRequestRepository.findByTeamMemberIdOrderByStartDateAsc(teamMemberId);
        }
        if (status != null) {
            return leaveRequestRepository.findByStatusOrderByStartDateAsc(status);
        }
        return findAllOrdered();
    }

    @Transactional
    public LeaveRequest create(LeaveRequestForm form) {
        validateDateRange(form);
        TeamMember teamMember = teamMemberService.findById(form.getTeamMemberId());
        validateNoOverlap(teamMember.getId(), form);

        LeaveRequest leaveRequest = new LeaveRequest(
                teamMember,
                form.getStartDate(),
                form.getEndDate(),
                form.getReason(),
                form.getStatus()
        );
        return leaveRequestRepository.save(leaveRequest);
    }

    @Transactional
    public void updateStatus(Long id, LeaveStatus status) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unknown leave request."));
        leaveRequest.setStatus(status);
    }

    private void validateDateRange(LeaveRequestForm form) {
        if (form.getStartDate() != null && form.getEndDate() != null && form.getStartDate().isAfter(form.getEndDate())) {
            throw new IllegalArgumentException("Start date must be before or equal to end date.");
        }
    }

    private void validateNoOverlap(Long teamMemberId, LeaveRequestForm form) {
        List<LeaveRequest> overlaps = leaveRequestRepository
                .findByTeamMemberIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        teamMemberId,
                        form.getEndDate(),
                        form.getStartDate()
                );
        if (!overlaps.isEmpty()) {
            throw new IllegalArgumentException("This team member already has a leave request overlapping these dates.");
        }
    }
}
