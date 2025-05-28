package com.example.shiftscheduler.model;

import org.junit.jupiter.api.Test;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class ShiftTest {

    @Test
    void testConstructorAndGetters() {
        UUID shiftId = UUID.randomUUID();
        TeamMember member = new TeamMember(UUID.randomUUID(), "Test Member", Role.JUNIOR);
        LocalDateTime startTime = LocalDateTime.of(2023, 1, 1, 9, 0); // Jan 1, 2023, 9:00 AM (Sunday)
        LocalDateTime endTime = LocalDateTime.of(2023, 1, 1, 17, 0); // Jan 1, 2023, 5:00 PM

        Shift shift = new Shift(shiftId, member, startTime, endTime);

        assertEquals(shiftId, shift.getShiftId(), "Shift ID should match constructor argument.");
        assertEquals(member, shift.getTeamMember(), "TeamMember should match constructor argument.");
        assertEquals(startTime, shift.getStartTime(), "Start time should match constructor argument.");
        assertEquals(endTime, shift.getEndTime(), "End time should match constructor argument.");
        assertEquals(DayOfWeek.SUNDAY, shift.getDayOfWeek(), "DayOfWeek should be derived correctly from startTime.");
    }

    @Test
    void testEqualsAndHashCode() {
        UUID shiftId1 = UUID.randomUUID();
        TeamMember member1 = new TeamMember(UUID.randomUUID(), "Member 1", Role.SENIOR);
        LocalDateTime startTime1 = LocalDateTime.of(2023, 1, 1, 9, 0);
        LocalDateTime endTime1 = LocalDateTime.of(2023, 1, 1, 17, 0);
        Shift shift1 = new Shift(shiftId1, member1, startTime1, endTime1);

        // Same ID, different attributes (should be equal as only shiftId is used in equals)
        TeamMember member2 = new TeamMember(UUID.randomUUID(), "Member 2", Role.JUNIOR);
        LocalDateTime startTime2 = LocalDateTime.of(2023, 1, 2, 9, 0);
        LocalDateTime endTime2 = LocalDateTime.of(2023, 1, 2, 17, 0);
        Shift shift1Again = new Shift(shiftId1, member2, startTime2, endTime2);

        UUID shiftId2 = UUID.randomUUID();
        Shift shift2 = new Shift(shiftId2, member1, startTime1, endTime1);


        // Test reflexivity
        assertEquals(shift1, shift1, "A shift should be equal to itself.");

        // Test symmetry: shift1 equals shift1Again because only ID is used in equals
        assertEquals(shift1, shift1Again, "Shifts with the same ID should be equal.");
        assertEquals(shift1Again, shift1, "Shifts with the same ID should be equal (symmetry).");

        // Test inequality based on ID
        assertNotEquals(shift1, shift2, "Shifts with different IDs should not be equal.");
        assertNotEquals(shift2, shift1, "Shifts with different IDs should not be equal (symmetry).");

        // Test null inequality
        assertNotEquals(shift1, null, "A shift should not be equal to null.");

        // Test with different class
        assertNotEquals(shift1, new Object(), "A shift should not be equal to an object of a different class.");
        
        // Test hash code consistency
        assertEquals(shift1.hashCode(), shift1Again.hashCode(), "Hash codes should be the same for shifts with the same ID.");
        
        // Test hash code difference for different IDs
        assertNotEquals(shift1.hashCode(), shift2.hashCode(), "Hash codes should be different for shifts with different IDs (highly likely).");
    }

    @Test
    void testToString() {
        UUID shiftId = UUID.fromString("c1b2a3e4-f5d6-7890-1234-567890abcdef");
        UUID memberId = UUID.fromString("a0b1c2d3-e4f5-6789-0123-456789abcdef");
        TeamMember member = new TeamMember(memberId, "String Member", Role.JUNIOR);
        LocalDateTime startTime = LocalDateTime.of(2023, 3, 15, 10, 30); // Wednesday
        LocalDateTime endTime = LocalDateTime.of(2023, 3, 15, 18, 30);

        Shift shift = new Shift(shiftId, member, startTime, endTime);

        String expectedMemberString = "TeamMember{id=a0b1c2d3-e4f5-6789-0123-456789abcdef, name='String Member', role=JUNIOR}";
        String expectedString = "Shift{shiftId=c1b2a3e4-f5d6-7890-1234-567890abcdef, teamMember=" + expectedMemberString + 
                                ", startTime=2023-03-15T10:30, endTime=2023-03-15T18:30, dayOfWeek=WEDNESDAY}";
        assertEquals(expectedString, shift.toString(), "toString output should match expected format.");
    }
}
