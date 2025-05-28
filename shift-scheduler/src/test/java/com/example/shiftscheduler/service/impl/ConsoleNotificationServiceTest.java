package com.example.shiftscheduler.service.impl;

import com.example.shiftscheduler.model.Role;
import com.example.shiftscheduler.model.Shift;
import com.example.shiftscheduler.model.TeamMember;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleNotificationServiceTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private ConsoleNotificationService notificationService;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outContent)); // Capture System.out
        notificationService = new ConsoleNotificationService();
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut); // Restore System.out
    }

    @Test
    void sendShiftNotification_validInput_printsToConsole() {
        TeamMember member = new TeamMember(UUID.randomUUID(), "Test Member", Role.SENIOR);
        LocalDateTime startTime = LocalDateTime.of(2023, 1, 1, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2023, 1, 1, 17, 0);
        Shift shift = new Shift(UUID.randomUUID(), member, startTime, endTime);

        notificationService.sendShiftNotification(member, shift);
        String output = outContent.toString();

        assertTrue(output.contains("Notification to Test Member"), "Output should contain member name.");
        assertTrue(output.contains("shift on 01 Jan 2023 (SUNDAY) from 09:00 to 17:00"), "Output should contain shift details.");
    }

    @Test
    void sendShiftNotification_nullMember_printsError() {
        LocalDateTime startTime = LocalDateTime.of(2023, 1, 1, 9, 0);
        LocalDateTime endTime = LocalDateTime.of(2023, 1, 1, 17, 0);
        Shift shift = new Shift(UUID.randomUUID(), null, startTime, endTime); // TeamMember in Shift might be null

        notificationService.sendShiftNotification(null, shift);
        String output = outContent.toString();
        assertTrue(output.contains("Cannot send notification: member or shift is null."), "Output should contain error for null member.");
    }
    
    @Test
    void sendShiftNotification_nullShift_printsError() {
        TeamMember member = new TeamMember(UUID.randomUUID(), "Test Member", Role.SENIOR);
        notificationService.sendShiftNotification(member, null);
        String output = outContent.toString();
        assertTrue(output.contains("Cannot send notification: member or shift is null."), "Output should contain error for null shift.");
    }


    @Test
    void sendBulkShiftNotifications_validList_printsToConsole() {
        TeamMember member1 = new TeamMember(UUID.randomUUID(), "Member A", Role.JUNIOR);
        Shift shift1 = new Shift(UUID.randomUUID(), member1, LocalDateTime.now(), LocalDateTime.now().plusHours(8));
        TeamMember member2 = new TeamMember(UUID.randomUUID(), "Member B", Role.INTERN);
        Shift shift2 = new Shift(UUID.randomUUID(), member2, LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(8));
        List<Shift> shifts = new ArrayList<>();
        shifts.add(shift1);
        shifts.add(shift2);

        notificationService.sendBulkShiftNotifications(shifts);
        String output = outContent.toString();

        assertTrue(output.contains("--- Sending Bulk Shift Notifications ---"), "Output should start with bulk header.");
        assertTrue(output.contains("Notification to Member A"), "Output should contain notification for Member A.");
        assertTrue(output.contains("Notification to Member B"), "Output should contain notification for Member B.");
        assertTrue(output.contains("--- Bulk Shift Notifications Sent ---"), "Output should end with bulk footer.");
    }

    @Test
    void sendBulkShiftNotifications_emptyList_printsMessage() {
        notificationService.sendBulkShiftNotifications(Collections.emptyList());
        String output = outContent.toString();
        assertTrue(output.contains("No shifts to send notifications for."), "Output should indicate no shifts to send.");
    }
    
    @Test
    void sendBulkShiftNotifications_nullList_printsMessage() {
        notificationService.sendBulkShiftNotifications(null);
        String output = outContent.toString();
        assertTrue(output.contains("No shifts to send notifications for."), "Output should handle null list gracefully.");
    }

    @Test
    void sendBulkShiftNotifications_listWithNullShift_skipsNull() {
        TeamMember member1 = new TeamMember(UUID.randomUUID(), "Member A", Role.JUNIOR);
        Shift shift1 = new Shift(UUID.randomUUID(), member1, LocalDateTime.now(), LocalDateTime.now().plusHours(8));
        List<Shift> shifts = new ArrayList<>();
        shifts.add(shift1);
        shifts.add(null); // Add a null shift

        notificationService.sendBulkShiftNotifications(shifts);
        String output = outContent.toString();

        assertTrue(output.contains("Notification to Member A"), "Output should contain notification for Member A.");
        assertTrue(output.contains("Skipping notification for a null shift or shift with no team member."), "Output should indicate skipping null shift.");
        assertFalse(output.contains("null") && output.contains("shift on"), "Should not try to format notification for null shift.");
    }
}
