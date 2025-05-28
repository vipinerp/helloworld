package com.example.shiftscheduler.service;

import com.example.shiftscheduler.model.Shift;
import com.example.shiftscheduler.model.TeamMember;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Service class responsible for generating shift schedules for both weekdays and weekends.
 * It manages team members, assigns shifts based on predefined rules, and tracks weekend duty counts
 * to ensure fair distribution of weekend work.
 */
@Service
public class ShiftService {

    private final List<TeamMember> teamMembers; // Should represent all team members in the system
    private final Random random;
    private final Map<TeamMember, Integer> weekendCounts; // Managed internally, final after constructor

    /**
     * Constructs a new ShiftService with a list of team members.
     * Initializes weekend duty counts for all members to zero.
     *
     * @param teamMembers The list of all {@link TeamMember} objects available for scheduling.
     *                    This list is defensively copied. Must not be null.
     */
    public ShiftService(List<TeamMember> teamMembers) {
        Objects.requireNonNull(teamMembers, "teamMembers list cannot be null");
        this.teamMembers = new ArrayList<>(teamMembers); // Store all members
        this.random = new Random();
        this.weekendCounts = new HashMap<>();
        // Initialize weekend counts for all members to 0
        for (TeamMember member : this.teamMembers) {
            this.weekendCounts.put(member, 0);
        }
    }

    /**
     * Generates shifts for weekdays (Monday to Friday) for a given week.
     * Assigns one member to a "First Shift" (6:30 AM - 3:30 PM) and the remaining available members
     * to a "General Shift" (10:30 AM - 7:30 PM).
     * Members who were on weekend duty are excluded from shifts on Monday and Tuesday.
     *
     * @param weekStartDate The start date of the week (should be a Monday).
     * @param membersOnWeekendDuty A set of {@link TeamMember} objects who were on duty the preceding weekend.
     *                             These members will be excluded from Monday and Tuesday shifts.
     * @return A list of {@link Shift} objects for the weekdays.
     */
    public List<Shift> generateWeekdayShifts(LocalDate weekStartDate, Set<TeamMember> membersOnWeekendDuty) {
        Objects.requireNonNull(weekStartDate, "weekStartDate cannot be null");
        Objects.requireNonNull(membersOnWeekendDuty, "membersOnWeekendDuty set cannot be null");

        List<Shift> weekdayShifts = new ArrayList<>();
        List<TeamMember> allMembersForWeekdays = new ArrayList<>(this.teamMembers); // Use a copy of all members

        for (int i = 0; i < 5; i++) { // Monday to Friday
            LocalDate currentDay = weekStartDate.plusDays(i);
            DayOfWeek day = currentDay.getDayOfWeek();

            List<TeamMember> availableMembers = new ArrayList<>(allMembersForWeekdays);
            if (day == DayOfWeek.MONDAY || day == DayOfWeek.TUESDAY) {
                availableMembers.removeAll(membersOnWeekendDuty);
            }

            if (availableMembers.isEmpty()) {
                // Not enough members for even the first shift, skip this day or handle as an error
                // For now, just skipping.
                continue;
            }

            // First Shift (6:30 AM - 3:30 PM IST)
            TeamMember firstShiftMember = availableMembers.get(random.nextInt(availableMembers.size()));
            LocalDateTime firstShiftStartTime = createDateTime(currentDay, 6, 30);
            LocalDateTime firstShiftEndTime = createDateTime(currentDay, 15, 30);
            weekdayShifts.add(new Shift(UUID.randomUUID(), firstShiftMember, firstShiftStartTime, firstShiftEndTime));

            // General Shift (10:30 AM - 7:30 PM IST)
            List<TeamMember> generalShiftMembers = availableMembers.stream()
                    .filter(member -> !member.equals(firstShiftMember))
                    .collect(Collectors.toList());

            LocalDateTime generalShiftStartTime = createDateTime(currentDay, 10, 30);
            LocalDateTime generalShiftEndTime = createDateTime(currentDay, 19, 30);

            // Assign remaining available members to the General Shift
            for (TeamMember member : generalShiftMembers) {
                weekdayShifts.add(new Shift(UUID.randomUUID(), member, generalShiftStartTime, generalShiftEndTime));
            }
        }
        return weekdayShifts;
    }

    /**
     * Generates shifts for the weekend (Saturday and Sunday) for a given week.
     * Assigns the four provided team members to two shifts per day:
     * - First Shift: 6:30 AM - 3:30 PM (2 members)
     * - Second Shift: 1:00 PM - 10:00 PM (2 members)
     * Each of the four members works one shift on Saturday and one shift on Sunday.
     * This method also updates the internal weekend duty count for the assigned members.
     *
     * @param weekStartDate The start date of the week (should be a Monday). The weekend shifts
     *                      will be for the Saturday and Sunday of this week.
     * @param membersAlreadyAssignedToWeekend A set of exactly 4 {@link TeamMember} objects who are
     *                                        assigned to work this weekend.
     * @return A list of 8 {@link Shift} objects for the weekend.
     * @throws IllegalArgumentException if {@code membersAlreadyAssignedToWeekend} is null or does not contain exactly 4 members.
     */
    public List<Shift> generateWeekendShifts(LocalDate weekStartDate, Set<TeamMember> membersAlreadyAssignedToWeekend) {
        Objects.requireNonNull(weekStartDate, "weekStartDate cannot be null");
        if (membersAlreadyAssignedToWeekend == null || membersAlreadyAssignedToWeekend.size() != 4) {
            throw new IllegalArgumentException("Exactly 4 team members must be assigned to weekend duty.");
        }

        List<Shift> weekendShifts = new ArrayList<>();
        List<TeamMember> weekendWorkers = new ArrayList<>(membersAlreadyAssignedToWeekend);

        LocalDate saturday = weekStartDate.plusDays(5); // Saturday is 5 days after Monday
        LocalDate sunday = weekStartDate.plusDays(6);   // Sunday is 6 days after Monday

        // Simple pairing: first 2 for first shift, next 2 for second shift
        TeamMember weekendMember1 = weekendWorkers.get(0);
        TeamMember weekendMember2 = weekendWorkers.get(1);
        TeamMember weekendMember3 = weekendWorkers.get(2);
        TeamMember weekendMember4 = weekendWorkers.get(3);
        
        // Update weekend counts for the assigned members
        for (TeamMember worker : membersAlreadyAssignedToWeekend) {
            this.weekendCounts.put(worker, this.weekendCounts.getOrDefault(worker, 0) + 1);
        }

        // Saturday Shifts
        // First Shift (6:30 AM - 3:30 PM IST)
        LocalDateTime satFirstShiftStart = createDateTime(saturday, 6, 30);
        LocalDateTime satFirstShiftEnd = createDateTime(saturday, 15, 30);
        weekendShifts.add(new Shift(UUID.randomUUID(), weekendMember1, satFirstShiftStart, satFirstShiftEnd));
        weekendShifts.add(new Shift(UUID.randomUUID(), weekendMember2, satFirstShiftStart, satFirstShiftEnd));

        // Second Shift (1:00 PM - 10:00 PM IST)
        LocalDateTime satSecondShiftStart = createDateTime(saturday, 13, 0);
        LocalDateTime satSecondShiftEnd = createDateTime(saturday, 22, 0);
        weekendShifts.add(new Shift(UUID.randomUUID(), weekendMember3, satSecondShiftStart, satSecondShiftEnd));
        weekendShifts.add(new Shift(UUID.randomUUID(), weekendMember4, satSecondShiftStart, satSecondShiftEnd));

        // Sunday Shifts (same members, same shift times but on Sunday)
        // First Shift (6:30 AM - 3:30 PM IST)
        LocalDateTime sunFirstShiftStart = createDateTime(sunday, 6, 30);
        LocalDateTime sunFirstShiftEnd = createDateTime(sunday, 15, 30);
        weekendShifts.add(new Shift(UUID.randomUUID(), weekendMember1, sunFirstShiftStart, sunFirstShiftEnd));
        weekendShifts.add(new Shift(UUID.randomUUID(), weekendMember2, sunFirstShiftStart, sunFirstShiftEnd));

        // Second Shift (1:00 PM - 10:00 PM IST)
        LocalDateTime sunSecondShiftStart = createDateTime(sunday, 13, 0);
        LocalDateTime sunSecondShiftEnd = createDateTime(sunday, 22, 0);
        weekendShifts.add(new Shift(UUID.randomUUID(), weekendMember3, sunSecondShiftStart, sunSecondShiftEnd));
        weekendShifts.add(new Shift(UUID.randomUUID(), weekendMember4, sunSecondShiftStart, sunSecondShiftEnd));

        return weekendShifts;
    }

    /**
     * Selects four team members for weekend duty based on their past weekend shift counts.
     * Members with fewer weekend shifts are prioritized. Ties are broken randomly.
     * This method uses the internal list of all team members and their weekend counts.
     *
     * @return A set of 4 {@link TeamMember} objects selected for the upcoming weekend duty.
     * @throws IllegalArgumentException if the total number of team members is less than 4.
     * @throws IllegalStateException if, for some unexpected reason, 4 members cannot be selected.
     */
    public Set<TeamMember> selectWeekendWorkers() {
        if (this.teamMembers == null || this.teamMembers.size() < 4) {
            throw new IllegalArgumentException("Not enough members to select for weekend duty. Need at least 4.");
        }

        List<TeamMember> candidates = new ArrayList<>(this.teamMembers);

        // Sort members by their weekend counts (ascending).
        // Then shuffle those with the same count to ensure randomness among ties.
        Collections.sort(candidates, (m1, m2) -> {
            int count1 = this.weekendCounts.getOrDefault(m1, 0); // Use internal weekendCounts
            int count2 = this.weekendCounts.getOrDefault(m2, 0); // Use internal weekendCounts
            if (count1 == count2) {
                return random.nextInt(3) - 1; // Randomly order ties (-1, 0, 1)
            }
            return Integer.compare(count1, count2);
        });
        
        Set<TeamMember> selectedWorkers = new HashSet<>();
        int membersToSelect = 4;
        for (TeamMember member : candidates) {
            if (selectedWorkers.size() < membersToSelect) {
                selectedWorkers.add(member);
            } else {
                break;
            }
        }
        
        if (selectedWorkers.size() < membersToSelect) {
             // This should ideally not happen if this.teamMembers.size() >= 4
            throw new IllegalStateException("Could not select enough members for weekend duty. Selected: " + selectedWorkers.size());
        }
        // The weekendCounts are updated in generateWeekendShifts after these selected workers are used.
        return selectedWorkers;
    }

    /**
     * Retrieves the current weekend duty counts for all team members.
     *
     * @return A {@link Map} where keys are {@link TeamMember} objects and values are their
     *         respective weekend shift counts. Returns a defensive copy.
     */
    public Map<TeamMember, Integer> getWeekendCounts() {
        return new HashMap<>(this.weekendCounts); // Return a copy
    }

    /**
     * Helper method to create a {@link LocalDateTime} object from a date and time.
     *
     * @param date The date part.
     * @param hour The hour of the day.
     * @param minute The minute of the hour.
     * @return The combined {@link LocalDateTime}.
     */
    private LocalDateTime createDateTime(LocalDate date, int hour, int minute) {
        return LocalDateTime.of(date, LocalTime.of(hour, minute));
    }
}
