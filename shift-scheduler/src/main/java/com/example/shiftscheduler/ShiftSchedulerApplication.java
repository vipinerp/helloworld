package com.example.shiftscheduler;

import com.example.shiftscheduler.model.Role;
import com.example.shiftscheduler.model.TeamMember;
import com.example.shiftscheduler.service.ShiftService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Main entry point for the Shift Scheduler Spring Boot application.
 * This class is responsible for bootstrapping the application and providing
 * essential beans, such as the ShiftService with initial data.
 */
@SpringBootApplication
public class ShiftSchedulerApplication {

    /**
     * The main method that starts the Spring Boot application.
     * @param args Command line arguments passed to the application.
     */
    public static void main(String[] args) {
        SpringApplication.run(ShiftSchedulerApplication.class, args);
    }

    /**
     * Creates and configures the ShiftService bean with an initial list of team members.
     * This bean is then available for dependency injection throughout the application.
     * The initial team consists of 12 members: 4 Seniors, 4 Juniors, and 4 Interns.
     *
     * @return An instance of ShiftService initialized with team members.
     */
    @Bean
    public ShiftService shiftService() {
        List<TeamMember> teamMembers = new ArrayList<>();
        // Add 4 SENIOR
        teamMembers.add(new TeamMember(UUID.randomUUID(), "Senior A", Role.SENIOR));
        teamMembers.add(new TeamMember(UUID.randomUUID(), "Senior B", Role.SENIOR));
        teamMembers.add(new TeamMember(UUID.randomUUID(), "Senior C", Role.SENIOR));
        teamMembers.add(new TeamMember(UUID.randomUUID(), "Senior D", Role.SENIOR));
        // Add 4 JUNIOR
        teamMembers.add(new TeamMember(UUID.randomUUID(), "Junior E", Role.JUNIOR));
        teamMembers.add(new TeamMember(UUID.randomUUID(), "Junior F", Role.JUNIOR));
        teamMembers.add(new TeamMember(UUID.randomUUID(), "Junior G", Role.JUNIOR));
        teamMembers.add(new TeamMember(UUID.randomUUID(), "Junior H", Role.JUNIOR));
        // Add 4 INTERN
        teamMembers.add(new TeamMember(UUID.randomUUID(), "Intern I", Role.INTERN));
        teamMembers.add(new TeamMember(UUID.randomUUID(), "Intern J", Role.INTERN));
        teamMembers.add(new TeamMember(UUID.randomUUID(), "Intern K", Role.INTERN));
        teamMembers.add(new TeamMember(UUID.randomUUID(), "Intern L", Role.INTERN));
        return new ShiftService(teamMembers);
    }
}
