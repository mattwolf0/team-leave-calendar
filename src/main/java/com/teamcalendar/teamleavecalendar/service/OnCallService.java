package com.teamcalendar.teamleavecalendar.service;

import com.teamcalendar.teamleavecalendar.model.LeaveRequest;
import com.teamcalendar.teamleavecalendar.model.LeaveStatus;
import com.teamcalendar.teamleavecalendar.model.TeamMember;
import com.teamcalendar.teamleavecalendar.repository.LeaveRequestRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OnCallService {

    private static final LocalDate ROTATION_ANCHOR_MONDAY = LocalDate.of(2026, 1, 5);
    private static final int DEFAULT_WEEKS_TO_SHOW = 8;

    private final TeamMemberService teamMemberService;
    private final LeaveRequestRepository leaveRequestRepository;

    public OnCallService(TeamMemberService teamMemberService, LeaveRequestRepository leaveRequestRepository) {
        this.teamMemberService = teamMemberService;
        this.leaveRequestRepository = leaveRequestRepository;
    }

    public List<OnCallWeek> getUpcomingSchedule() {
        return getSchedule(LocalDate.now(), DEFAULT_WEEKS_TO_SHOW);
    }

    public List<OnCallWeek> getSchedule(LocalDate startDate, int numberOfWeeks) {
        List<TeamMember> teamMembers = teamMemberService.findAllOrdered();
        if (teamMembers.isEmpty()) {
            return List.of();
        }

        LocalDate firstMonday = startDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return java.util.stream.IntStream.range(0, numberOfWeeks)
                .mapToObj(index -> buildWeek(firstMonday.plusWeeks(index), teamMembers))
                .toList();
    }

    private OnCallWeek buildWeek(LocalDate weekStart, List<TeamMember> teamMembers) {
        LocalDate weekEnd = weekStart.plusDays(6);
        TeamMember onCallMember = findOnCallMember(weekStart, teamMembers);
        List<LeaveRequest> conflicts = leaveRequestRepository
                .findByTeamMemberIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        onCallMember.getId(),
                        LeaveStatus.APPROVED,
                        weekEnd,
                        weekStart
                );
        TeamMember replacementSuggestion = conflicts.isEmpty()
                ? null
                : findReplacementSuggestion(onCallMember, weekStart, weekEnd, teamMembers);
        return new OnCallWeek(weekStart, weekEnd, onCallMember, !conflicts.isEmpty(), conflicts, replacementSuggestion);
    }

    private TeamMember findOnCallMember(LocalDate weekStart, List<TeamMember> teamMembers) {
        long weeksSinceAnchor = ChronoUnit.WEEKS.between(ROTATION_ANCHOR_MONDAY, weekStart);
        int index = Math.floorMod(weeksSinceAnchor, teamMembers.size());
        return teamMembers.get(index);
    }

    private TeamMember findReplacementSuggestion(
            TeamMember onCallMember,
            LocalDate weekStart,
            LocalDate weekEnd,
            List<TeamMember> teamMembers
    ) {
        int onCallIndex = teamMembers.indexOf(onCallMember);
        for (int offset = 1; offset < teamMembers.size(); offset++) {
            TeamMember candidate = teamMembers.get((onCallIndex + offset) % teamMembers.size());
            if (!hasApprovedLeaveDuring(candidate, weekStart, weekEnd)) {
                return candidate;
            }
        }
        return null;
    }

    private boolean hasApprovedLeaveDuring(TeamMember teamMember, LocalDate weekStart, LocalDate weekEnd) {
        return !leaveRequestRepository
                .findByTeamMemberIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        teamMember.getId(),
                        LeaveStatus.APPROVED,
                        weekEnd,
                        weekStart
                )
                .isEmpty();
    }

    public record OnCallWeek(
            LocalDate weekStart,
            LocalDate weekEnd,
            TeamMember onCallMember,
            boolean conflict,
            List<LeaveRequest> conflictingApprovedLeaveRequests,
            TeamMember replacementSuggestion
    ) {
    }
}
