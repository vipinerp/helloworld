package com.example.shiftscheduler.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class ScheduleTest {

    @Test
    void testConstructorAndGetters_WithInitialShifts() {
        LocalDate weekStartDate = LocalDate.of(2023, 1, 2); // A Monday
        TeamMember member = new TeamMember(UUID.randomUUID(), "Member", Role.SENIOR);
        Shift shift1 = new Shift(UUID.randomUUID(), member, LocalDateTime.now(), LocalDateTime.now().plusHours(8));
        Shift shift2 = new Shift(UUID.randomUUID(), member, LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(8));
        List<Shift> initialShifts = new ArrayList<>();
        initialShifts.add(shift1);
        initialShifts.add(shift2);

        Schedule schedule = new Schedule(weekStartDate, initialShifts);

        assertEquals(weekStartDate, schedule.getWeekStartDate(), "Week start date should match constructor argument.");
        assertEquals(2, schedule.getShifts().size(), "Number of shifts should match initial list size.");
        assertTrue(schedule.getShifts().contains(shift1), "Shifts list should contain shift1.");
        assertTrue(schedule.getShifts().contains(shift2), "Shifts list should contain shift2.");

        // Test that modifying the original list doesn't affect the schedule's list (immutability of internal list copy)
        initialShifts.remove(shift1);
        assertEquals(2, schedule.getShifts().size(), "Schedule's shifts should not be affected by external list modification.");
    }

    @Test
    void testConstructorAndGetters_EmptyShifts() {
        LocalDate weekStartDate = LocalDate.of(2023, 1, 2);
        Schedule schedule = new Schedule(weekStartDate);

        assertEquals(weekStartDate, schedule.getWeekStartDate(), "Week start date should match constructor argument.");
        assertTrue(schedule.getShifts().isEmpty(), "Shifts list should be empty initially.");
    }

    @Test
    void testAddShift() {
        LocalDate weekStartDate = LocalDate.of(2023, 1, 2);
        Schedule schedule = new Schedule(weekStartDate);
        assertTrue(schedule.getShifts().isEmpty(), "Shifts list should be empty initially.");

        TeamMember member = new TeamMember(UUID.randomUUID(), "Member", Role.JUNIOR);
        Shift newShift = new Shift(UUID.randomUUID(), member, LocalDateTime.now(), LocalDateTime.now().plusHours(8));
        schedule.addShift(newShift);

        assertEquals(1, schedule.getShifts().size(), "Shifts list should contain one shift after adding.");
        assertTrue(schedule.getShifts().contains(newShift), "Shifts list should contain the added shift.");
    }
    
    @Test
    void testGetShifts_ReturnsCopy() {
        LocalDate weekStartDate = LocalDate.of(2023, 1, 2);
        Schedule schedule = new Schedule(weekStartDate);
        TeamMember member = new TeamMember(UUID.randomUUID(), "Member", Role.INTERN);
        Shift shift = new Shift(UUID.randomUUID(), member, LocalDateTime.now(), LocalDateTime.now().plusHours(8));
        schedule.addShift(shift);

        List<Shift> shifts1 = schedule.getShifts();
        assertEquals(1, shifts1.size());

        // Modify the list returned by getShifts()
        shifts1.remove(shift); 
        
        // Check if the original list in Schedule object is modified
        List<Shift> shifts2 = schedule.getShifts();
        assertEquals(1, shifts2.size(), "Modifying the list returned by getShifts() should not affect the internal list.");
    }

    @Test
    void testToString() {
        LocalDate weekStartDate = LocalDate.of(2023, 1, 2);
        Schedule schedule = new Schedule(weekStartDate);
        TeamMember member = new TeamMember(UUID.randomUUID(), "Member", Role.INTERN);
        Shift shift = new Shift(UUID.randomUUID(), member, 
                                LocalDateTime.of(2023, 1, 2, 9, 0), 
                                LocalDateTime.of(2023, 1, 2, 17, 0));
        schedule.addShift(shift);

        String expectedShiftString = shift.toString(); // Relies on Shift.toString() being correct
        String expectedString = "Schedule{weekStartDate=2023-01-02, shifts=[" + expectedShiftString + "]}";
        assertEquals(expectedString, schedule.toString(), "toString output should match expected format.");
    }
}
