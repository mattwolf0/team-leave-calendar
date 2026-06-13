package com.teamcalendar.teamleavecalendar.repository;

import com.teamcalendar.teamleavecalendar.model.LeaveRequest;
import com.teamcalendar.teamleavecalendar.model.LeaveStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findAllByOrderByStartDateAsc();

    List<LeaveRequest> findByTeamMemberIdOrderByStartDateAsc(Long teamMemberId);

    List<LeaveRequest> findByStatusOrderByStartDateAsc(LeaveStatus status);

    List<LeaveRequest> findByTeamMemberIdAndStatusOrderByStartDateAsc(Long teamMemberId, LeaveStatus status);

    List<LeaveRequest> findByTeamMemberIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long teamMemberId,
            LocalDate endDate,
            LocalDate startDate
    );

    List<LeaveRequest> findByTeamMemberIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long teamMemberId,
            LeaveStatus status,
            LocalDate weekEnd,
            LocalDate weekStart
    );
}
