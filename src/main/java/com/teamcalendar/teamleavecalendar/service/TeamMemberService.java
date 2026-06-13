package com.teamcalendar.teamleavecalendar.service;

import com.teamcalendar.teamleavecalendar.model.TeamMember;
import com.teamcalendar.teamleavecalendar.repository.TeamMemberRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TeamMemberService {

    private final TeamMemberRepository teamMemberRepository;

    public TeamMemberService(TeamMemberRepository teamMemberRepository) {
        this.teamMemberRepository = teamMemberRepository;
    }

    public List<TeamMember> findAllOrdered() {
        return teamMemberRepository.findAllByOrderByRotationOrderAsc();
    }

    public TeamMember findById(Long id) {
        return teamMemberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unknown team member."));
    }
}
