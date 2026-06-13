package com.teamcalendar.teamleavecalendar.repository;

import com.teamcalendar.teamleavecalendar.model.TeamMember;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {

    List<TeamMember> findAllByOrderByRotationOrderAsc();

    boolean existsByName(String name);
}
