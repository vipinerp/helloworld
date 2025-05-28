package com.example.shiftscheduler.service;

import com.example.shiftscheduler.model.Role;
import com.example.shiftscheduler.model.Shift;
import com.example.shiftscheduler.model.TeamMember;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ShiftServiceTest {

    private List<TeamMember> testMembers;
    private ShiftService shiftService;

    private TeamMember findMemberByName(String name) {
        return testMembers.stream().filter(m -> m.getName().equals(name)).findFirst().orElse(null);
    }

    @BeforeEach
    void setUp() {
        testMembers = new ArrayList<>();
        // Create 12 members for testing
        for (int i = 0; i < 4; i++) {
            testMembers.add(new TeamMember(UUID.randomUUID(), "Senior " + (i + 1), Role.SENIOR));
            testMembers.add(new TeamMember(UUID.randomUUID(), "Junior " + (i + 1), Role.JUNIOR));
            testMembers.add(new TeamMember(UUID.randomUUID(), "Intern " + (i + 1), Role.INTERN));
        }
        shiftService = new ShiftService(testMembers);
    }

    @Test
    void testSelectWeekendWorkers_selectsExactlyFour() {
        Set<TeamMember> weekendWorkers = shiftService.selectWeekendWorkers();
        assertEquals(4, weekendWorkers.size(), "Should select exactly 4 members for weekend duty.");
    }

    @Test
    void testSelectWeekendWorkers_fairness() {
        // Simulate some members having done more weekend shifts
        // This requires modifying the internal state or having a way to influence it.
        // For this test, we'll run selection multiple times and check if counts are updated and influence next selection.

        ShiftService serviceWithTrackedCounts = new ShiftService(testMembers); // Fresh service for this test

        // First selection
        Set<TeamMember> firstBatch = serviceWithTrackedCounts.selectWeekendWorkers();
        assertEquals(4, firstBatch.size());
        // Manually update counts for the first batch as if they worked a weekend
        firstBatch.forEach(member -> serviceWithTrackedCounts.getWeekendCounts().put(member, 1));


        // Second selection - expect different members or at least not all the same
        Set<TeamMember> secondBatch = serviceWithTrackedCounts.selectWeekendWorkers();
        assertEquals(4, secondBatch.size());

        // Check that not all members from the first batch are in the second batch
        // (assuming enough members are available for rotation)
        long overlapCount = firstBatch.stream().filter(secondBatch::contains).count();
        assertTrue(overlapCount < 4, "Second batch should ideally not be identical to the first if counts are considered.");
        
        // Verify that members from the first batch now have higher counts (implicitly tested by selection logic)
    }
    
    @Test
    void testSelectWeekendWorkers_allEqualCounts() {
        // With a fresh service, all counts are 0
        Set<TeamMember> weekendWorkers = shiftService.selectWeekendWorkers();
        assertEquals(4, weekendWorkers.size(), "Should select 4 members even if all have equal counts.");
    }


    @Test
    void testGenerateWeekendShifts_generatesEightShiftsAndUpdatesCounts() {
        LocalDate weekStartDate = LocalDate.now().with(DayOfWeek.MONDAY);
        Set<TeamMember> selectedWorkers = new HashSet<>(testMembers.subList(0, 4));

        List<Shift> weekendShifts = shiftService.generateWeekendShifts(weekStartDate, selectedWorkers);
        assertEquals(8, weekendShifts.size(), "Should generate 8 shifts for the weekend.");

        Map<DayOfWeek, List<Shift>> shiftsByDay = weekendShifts.stream()
                .collect(Collectors.groupingBy(Shift::getDayOfWeek));

        assertTrue(shiftsByDay.containsKey(DayOfWeek.SATURDAY) && shiftsByDay.get(DayOfWeek.SATURDAY).size() == 4, "Saturday should have 4 shifts.");
        assertTrue(shiftsByDay.containsKey(DayOfWeek.SUNDAY) && shiftsByDay.get(DayOfWeek.SUNDAY).size() == 4, "Sunday should have 4 shifts.");

        LocalTime firstShiftStart = LocalTime.of(6, 30);
        LocalTime firstShiftEnd = LocalTime.of(15, 30);
        LocalTime secondShiftStart = LocalTime.of(13, 0);
        LocalTime secondShiftEnd = LocalTime.of(22, 0);

        for (Shift shift : weekendShifts) {
            assertTrue(selectedWorkers.contains(shift.getTeamMember()), "Shift member must be from selected workers.");
            DayOfWeek day = shift.getDayOfWeek();
            assertTrue(day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY, "Weekend shifts should be on Sat or Sun.");

            if (shift.getStartTime().toLocalTime().equals(firstShiftStart)) {
                assertEquals(firstShiftEnd, shift.getEndTime().toLocalTime(), "First shift end time mismatch.");
            } else if (shift.getStartTime().toLocalTime().equals(secondShiftStart)) {
                assertEquals(secondShiftEnd, shift.getEndTime().toLocalTime(), "Second shift end time mismatch.");
            } else {
                fail("Unexpected shift start time for weekend: " + shift.getStartTime());
            }
        }
        
        // Verify counts updated
        Map<TeamMember, Integer> counts = shiftService.getWeekendCounts();
        for(TeamMember worker : selectedWorkers) {
            assertEquals(1, counts.getOrDefault(worker, 0), "Weekend count for " + worker.getName() + " should be 1.");
        }
        // Verify counts for non-selected members remain 0
         for(TeamMember nonWorker : testMembers.subList(4, testMembers.size())) {
            assertEquals(0, counts.getOrDefault(nonWorker, 0), "Weekend count for " + nonWorker.getName() + " should be 0.");
        }
    }

    @Test
    void testGenerateWeekdayShifts_noWeekendDuty() {
        LocalDate weekStartDate = LocalDate.now().with(DayOfWeek.MONDAY);
        Set<TeamMember> noWeekendDuty = new HashSet<>();
        List<Shift> weekdayShifts = shiftService.generateWeekdayShifts(weekStartDate, noWeekendDuty);

        // Expect (1 first shift + (12-1) general shifts) * 5 days = 1 + 11 = 12 shifts per day * 5 = 60
        // This assumes all 12 members are available for weekdays.
        assertEquals(12 * 5, weekdayShifts.size(), "Should generate 60 weekday shifts when all 12 members are available.");

        for (int i = 0; i < 5; i++) {
            LocalDate currentDay = weekStartDate.plusDays(i);
            long firstShiftsOnDay = weekdayShifts.stream()
                .filter(s -> s.getStartTime().toLocalDate().equals(currentDay) && s.getStartTime().toLocalTime().equals(LocalTime.of(6,30)))
                .count();
            assertEquals(1, firstShiftsOnDay, "Should be 1 first shift on " + currentDay.getDayOfWeek());

            long generalShiftsOnDay = weekdayShifts.stream()
                .filter(s -> s.getStartTime().toLocalDate().equals(currentDay) && s.getStartTime().toLocalTime().equals(LocalTime.of(10,30)))
                .count();
            assertEquals(testMembers.size() - 1, generalShiftsOnDay, "Should be 11 general shifts on " + currentDay.getDayOfWeek());
        }
    }
    
    @Test
    void testGenerateWeekdayShifts_withFourOnWeekendDuty() {
        LocalDate weekStartDate = LocalDate.now().with(DayOfWeek.MONDAY);
        Set<TeamMember> weekendDutyMembers = new HashSet<>(testMembers.subList(0, 4)); // First 4 members did weekend duty
        
        List<Shift> weekdayShifts = shiftService.generateWeekdayShifts(weekStartDate, weekendDutyMembers);

        // On Monday and Tuesday, 4 members are off. 12 - 4 = 8 members available.
        // So, 1 first shift + (8-1) = 7 general shifts = 8 shifts per day for Mon, Tue.
        // Total (8 shifts * 2 days) = 16 shifts.
        // On Wed, Thu, Fri, all 12 members are available.
        // So, 1 first shift + (12-1) = 11 general shifts = 12 shifts per day for Wed, Thu, Fri.
        // Total (12 shifts * 3 days) = 36 shifts.
        // Total expected: 16 + 36 = 52 shifts.
        assertEquals(52, weekdayShifts.size(), "Should generate correct number of weekday shifts considering weekend duty.");

        for (Shift shift : weekdayShifts) {
            DayOfWeek day = shift.getDayOfWeek();
            if (day == DayOfWeek.MONDAY || day == DayOfWeek.TUESDAY) {
                assertFalse(weekendDutyMembers.contains(shift.getTeamMember()),
                    "Weekend duty members should not have shifts on " + day);
            }
        }
        
        // Check Wednesday: weekend duty members should be available
        LocalDate wednesday = weekStartDate.plusDays(2);
        long wednesdayShiftsForWeekendMember = weekdayShifts.stream()
            .filter(s -> s.getStartTime().toLocalDate().equals(wednesday) && weekendDutyMembers.contains(s.getTeamMember()))
            .count();
        // Each of the 4 weekend members should have one general shift on Wednesday
        // (assuming none of them get the single first shift slot by chance)
        // This test might be flaky if a weekend member gets the first shift.
        // A more robust check: ensure all 12 members are scheduled on Wednesday.
        long distinctMembersOnWednesday = weekdayShifts.stream()
            .filter(s -> s.getStartTime().toLocalDate().equals(wednesday))
            .map(Shift::getTeamMember)
            .distinct()
            .count();
        assertEquals(testMembers.size(), distinctMembersOnWednesday, "All members should be scheduled on Wednesday.");
    }
}
