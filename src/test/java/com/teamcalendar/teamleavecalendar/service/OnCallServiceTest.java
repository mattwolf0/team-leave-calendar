package com.teamcalendar.teamleavecalendar.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamcalendar.teamleavecalendar.dto.LeaveRequestForm;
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
class OnCallServiceTest {

    private final OnCallService onCallService;
    private final LeaveRequestService leaveRequestService;
    private final TeamMemberService teamMemberService;

    @Autowired
    OnCallServiceTest(
            OnCallService onCallService,
            LeaveRequestService leaveRequestService,
            TeamMemberService teamMemberService
    ) {
        this.onCallService = onCallService;
        this.leaveRequestService = leaveRequestService;
        this.teamMemberService = teamMemberService;
    }

    @Test
    void shouldRotateOnCallMembersWeeklyFromAnchorDate() {
        List<String> expectedNames = teamMemberService.findAllOrdered().stream()
                .map(TeamMember::getName)
                .toList();

        List<String> names = onCallService.getSchedule(LocalDate.of(2026, 1, 5), 5).stream()
                .map(week -> week.onCallMember().getName())
                .toList();

        assertThat(names).containsExactly(
                expectedNames.get(0),
                expectedNames.get(1),
                expectedNames.get(2),
                expectedNames.get(3),
                expectedNames.get(0)
        );
    }

    @Test
    void shouldBuildScheduleWeeksFromMondayToSunday() {
        OnCallService.OnCallWeek week = onCallService.getSchedule(LocalDate.of(2026, 1, 7), 1).getFirst();

        assertThat(week.weekStart()).isEqualTo(LocalDate.of(2026, 1, 5));
        assertThat(week.weekEnd()).isEqualTo(LocalDate.of(2026, 1, 11));
    }

    @Test
    void shouldShowConflictOnlyWhenOnCallMemberHasApprovedLeave() {
        leaveRequestService.create(form(memberNameAt(0), "2026-01-06", "2026-01-06", LeaveStatus.APPROVED));

        OnCallService.OnCallWeek week = onCallService.getSchedule(LocalDate.of(2026, 1, 5), 1).getFirst();

        assertThat(week.conflict()).isTrue();
        assertThat(week.conflictingApprovedLeaveRequests()).hasSize(1);
    }

    @Test
    void shouldSuggestNextAvailableReplacementWhenOnCallMemberIsOnApprovedLeave() {
        leaveRequestService.create(form(memberNameAt(0), "2026-01-06", "2026-01-06", LeaveStatus.APPROVED));

        OnCallService.OnCallWeek week = onCallService.getSchedule(LocalDate.of(2026, 1, 5), 1).getFirst();

        assertThat(week.conflict()).isTrue();
        assertThat(week.replacementSuggestion()).isNotNull();
        assertThat(week.replacementSuggestion().getName()).isEqualTo(memberNameAt(1));
    }

    @Test
    void shouldSkipReplacementMemberWhoAlsoHasApprovedLeave() {
        leaveRequestService.create(form(memberNameAt(0), "2026-01-06", "2026-01-06", LeaveStatus.APPROVED));
        leaveRequestService.create(form(memberNameAt(1), "2026-01-06", "2026-01-06", LeaveStatus.APPROVED));

        OnCallService.OnCallWeek week = onCallService.getSchedule(LocalDate.of(2026, 1, 5), 1).getFirst();

        assertThat(week.conflict()).isTrue();
        assertThat(week.replacementSuggestion()).isNotNull();
        assertThat(week.replacementSuggestion().getName()).isEqualTo(memberNameAt(2));
    }

    @Test
    void shouldReturnNoReplacementWhenAllOtherMembersAreUnavailable() {
        leaveRequestService.create(form(memberNameAt(0), "2026-01-06", "2026-01-06", LeaveStatus.APPROVED));
        leaveRequestService.create(form(memberNameAt(1), "2026-01-06", "2026-01-06", LeaveStatus.APPROVED));
        leaveRequestService.create(form(memberNameAt(2), "2026-01-06", "2026-01-06", LeaveStatus.APPROVED));
        leaveRequestService.create(form(memberNameAt(3), "2026-01-06", "2026-01-06", LeaveStatus.APPROVED));

        OnCallService.OnCallWeek week = onCallService.getSchedule(LocalDate.of(2026, 1, 5), 1).getFirst();

        assertThat(week.conflict()).isTrue();
        assertThat(week.replacementSuggestion()).isNull();
    }

    @Test
    void shouldIgnorePendingAndRejectedLeaveWhenCheckingOnCallConflicts() {
        leaveRequestService.create(form(memberNameAt(1), "2026-01-12", "2026-01-12", LeaveStatus.PENDING));
        leaveRequestService.create(form(memberNameAt(2), "2026-01-19", "2026-01-19", LeaveStatus.REJECTED));

        List<OnCallService.OnCallWeek> weeks = onCallService.getSchedule(LocalDate.of(2026, 1, 12), 2);

        assertThat(weeks.getFirst().conflict()).isFalse();
        assertThat(weeks.get(1).conflict()).isFalse();
        assertThat(weeks.getFirst().replacementSuggestion()).isNull();
        assertThat(weeks.get(1).replacementSuggestion()).isNull();
    }

    @Test
    void shouldIgnorePendingAndRejectedLeaveWhenSuggestingReplacement() {
        leaveRequestService.create(form(memberNameAt(0), "2026-01-06", "2026-01-06", LeaveStatus.APPROVED));
        leaveRequestService.create(form(memberNameAt(1), "2026-01-06", "2026-01-06", LeaveStatus.PENDING));
        leaveRequestService.create(form(memberNameAt(2), "2026-01-06", "2026-01-06", LeaveStatus.REJECTED));

        OnCallService.OnCallWeek week = onCallService.getSchedule(LocalDate.of(2026, 1, 5), 1).getFirst();

        assertThat(week.conflict()).isTrue();
        assertThat(week.replacementSuggestion()).isNotNull();
        assertThat(week.replacementSuggestion().getName()).isEqualTo(memberNameAt(1));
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
        return teamMemberService.findAllOrdered().stream()
                .filter(member -> member.getName().equals(memberName))
                .findFirst()
                .map(TeamMember::getId)
                .orElseThrow();
    }

    private String memberNameAt(int index) {
        return teamMemberService.findAllOrdered().get(index).getName();
    }
}
