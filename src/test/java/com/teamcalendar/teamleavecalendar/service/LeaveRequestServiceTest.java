package com.teamcalendar.teamleavecalendar.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.teamcalendar.teamleavecalendar.dto.LeaveRequestForm;
import com.teamcalendar.teamleavecalendar.model.LeaveRequest;
import com.teamcalendar.teamleavecalendar.model.LeaveStatus;
import com.teamcalendar.teamleavecalendar.model.TeamMember;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class LeaveRequestServiceTest {

    private final LeaveRequestService leaveRequestService;
    private final TeamMemberService teamMemberService;

    @Autowired
    LeaveRequestServiceTest(LeaveRequestService leaveRequestService, TeamMemberService teamMemberService) {
        this.leaveRequestService = leaveRequestService;
        this.teamMemberService = teamMemberService;
    }

    @Test
    void shouldCreateLeaveRequestWhenFormIsValid() {
        String firstMember = memberNameAt(0);
        LeaveRequest leaveRequest = leaveRequestService.create(form(firstMember, "2026-02-02", "2026-02-04", LeaveStatus.PENDING));

        assertThat(leaveRequest.getId()).isNotNull();
        assertThat(leaveRequest.getTeamMember().getName()).isEqualTo(firstMember);
        assertThat(leaveRequest.getStatus()).isEqualTo(LeaveStatus.PENDING);
    }

    @Test
    void shouldRejectLeaveWhenStartDateIsAfterEndDate() {
        LeaveRequestForm form = form(memberNameAt(0), "2026-02-10", "2026-02-09", LeaveStatus.PENDING);

        assertThatThrownBy(() -> leaveRequestService.create(form))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Start date");
    }

    @Test
    void shouldRejectLeaveWhenDateRangeOverlapsForSameTeamMember() {
        String firstMember = memberNameAt(0);
        leaveRequestService.create(form(firstMember, "2026-03-01", "2026-03-05", LeaveStatus.PENDING));

        assertThatThrownBy(() -> leaveRequestService.create(form(firstMember, "2026-03-04", "2026-03-08", LeaveStatus.PENDING)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("overlapping");
    }

    @Test
    void shouldAllowSameDateRangeForDifferentTeamMembers() {
        String firstMember = memberNameAt(0);
        String secondMember = memberNameAt(1);
        leaveRequestService.create(form(firstMember, "2026-04-01", "2026-04-03", LeaveStatus.PENDING));
        LeaveRequest secondLeave = leaveRequestService.create(form(secondMember, "2026-04-01", "2026-04-03", LeaveStatus.PENDING));

        assertThat(secondLeave.getTeamMember().getName()).isEqualTo(secondMember);
    }

    @Test
    void shouldTreatTouchingDateRangesAsOverlap() {
        String firstMember = memberNameAt(0);
        leaveRequestService.create(form(firstMember, "2026-05-10", "2026-05-12", LeaveStatus.PENDING));

        assertThatThrownBy(() -> leaveRequestService.create(form(firstMember, "2026-05-12", "2026-05-15", LeaveStatus.PENDING)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("overlapping");
    }

    @Test
    void shouldReturnAllLeaveRequestsWhenNoFiltersAreUsed() {
        leaveRequestService.create(form(memberNameAt(0), "2026-06-01", "2026-06-02", LeaveStatus.PENDING));
        leaveRequestService.create(form(memberNameAt(1), "2026-06-03", "2026-06-04", LeaveStatus.APPROVED));

        List<LeaveRequest> results = leaveRequestService.findFiltered(null, null);

        assertThat(results).hasSize(2);
    }

    @Test
    void shouldFilterLeaveRequestsByTeamMember() {
        String firstMember = memberNameAt(0);
        String secondMember = memberNameAt(1);
        leaveRequestService.create(form(firstMember, "2026-07-01", "2026-07-02", LeaveStatus.PENDING));
        leaveRequestService.create(form(secondMember, "2026-07-03", "2026-07-04", LeaveStatus.APPROVED));

        List<LeaveRequest> results = leaveRequestService.findFiltered(memberId(firstMember), null);

        assertThat(results)
                .hasSize(1)
                .allMatch(leave -> leave.getTeamMember().getName().equals(firstMember));
    }

    @Test
    void shouldFilterLeaveRequestsByStatus() {
        leaveRequestService.create(form(memberNameAt(0), "2026-08-01", "2026-08-02", LeaveStatus.PENDING));
        leaveRequestService.create(form(memberNameAt(1), "2026-08-03", "2026-08-04", LeaveStatus.APPROVED));

        List<LeaveRequest> results = leaveRequestService.findFiltered(null, LeaveStatus.APPROVED);

        assertThat(results)
                .hasSize(1)
                .allMatch(leave -> leave.getStatus() == LeaveStatus.APPROVED);
    }

    @Test
    void shouldFilterLeaveRequestsByTeamMemberAndStatus() {
        String firstMember = memberNameAt(0);
        String secondMember = memberNameAt(1);
        leaveRequestService.create(form(firstMember, "2026-09-01", "2026-09-02", LeaveStatus.PENDING));
        leaveRequestService.create(form(firstMember, "2026-09-03", "2026-09-04", LeaveStatus.APPROVED));
        leaveRequestService.create(form(secondMember, "2026-09-05", "2026-09-06", LeaveStatus.APPROVED));

        List<LeaveRequest> results = leaveRequestService.findFiltered(memberId(firstMember), LeaveStatus.APPROVED);

        assertThat(results)
                .hasSize(1)
                .allMatch(leave -> leave.getTeamMember().getName().equals(firstMember))
                .allMatch(leave -> leave.getStatus() == LeaveStatus.APPROVED);
    }

    private LeaveRequestForm form(String memberName, String startDate, String endDate, LeaveStatus status) {
        LeaveRequestForm form = new LeaveRequestForm();
        form.setTeamMemberId(memberId(memberName));
        form.setStartDate(LocalDate.parse(startDate));
        form.setEndDate(LocalDate.parse(endDate));
        form.setReason("Vacation");
        form.setStatus(status);
        return form;
    }

    private Long memberId(String memberName) {
        return teamMembers().stream()
                .filter(member -> member.getName().equals(memberName))
                .findFirst()
                .map(TeamMember::getId)
                .orElseThrow();
    }

    private String memberNameAt(int index) {
        return teamMembers().get(index).getName();
    }

    private List<TeamMember> teamMembers() {
        return teamMemberService.findAllOrdered();
    }
}
