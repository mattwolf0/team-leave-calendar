package com.teamcalendar.teamleavecalendar.config;

import com.teamcalendar.teamleavecalendar.model.TeamMember;
import com.teamcalendar.teamleavecalendar.repository.TeamMemberRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TeamMemberRepository teamMemberRepository;
    private final List<String> seedMemberNames;

    public DataInitializer(
            TeamMemberRepository teamMemberRepository,
            @Value("${team-calendar.seed-member-names}") List<String> seedMemberNames) {
        this.teamMemberRepository = teamMemberRepository;
        this.seedMemberNames = seedMemberNames;
    }

    @Override
    public void run(String... args) {
        for (int index = 0; index < seedMemberNames.size(); index++) {
            seedTeamMember(seedMemberNames.get(index).trim(), index);
        }
    }

    private void seedTeamMember(String name, int rotationOrder) {
        if (!name.isBlank() && !teamMemberRepository.existsByName(name)) {
            teamMemberRepository.save(new TeamMember(name, rotationOrder));
        }
    }
}
