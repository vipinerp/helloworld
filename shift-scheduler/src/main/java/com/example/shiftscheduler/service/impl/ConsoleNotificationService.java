package com.example.shiftscheduler.service.impl;

import com.example.shiftscheduler.model.Shift;
import com.example.shiftscheduler.model.TeamMember;
import com.example.shiftscheduler.service.NotificationService;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * A console-based implementation of the {@link NotificationService}.
 * This service prints shift notifications to the standard output.
 * It serves as a placeholder for a more sophisticated notification system (e.g., email, SMS).
 */
@Service
public class ConsoleNotificationService implements NotificationService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Sends a single shift notification to the console.
     * The notification includes the team member's name, shift date, day of the week,
     * and start/end times.
     * If the member or shift is null, an error message is printed.
     *
     * @param member The {@link TeamMember} to notify.
     * @param shift The {@link Shift} details to include in the notification.
     */
    @Override
    public void sendShiftNotification(TeamMember member, Shift shift) {
        if (member == null || shift == null) {
            System.out.println("Cannot send notification: member or shift is null.");
            return;
        }
        String message = String.format("Notification to %s: You have a shift on %s (%s) from %s to %s.",
                member.getName(),
                shift.getStartTime().toLocalDate().format(DATE_FORMATTER),
                shift.getDayOfWeek(),
                shift.getStartTime().toLocalTime().format(TIME_FORMATTER),
                shift.getEndTime().toLocalTime().format(TIME_FORMATTER)
        );
        System.out.println(message);
    }

    /**
     * Sends notifications for a list of shifts to the console.
     * It iterates through the provided list and calls {@link #sendShiftNotification(TeamMember, Shift)}
     * for each shift. Handles null shifts or shifts with no assigned member gracefully by printing a message.
     *
     * @param shifts A list of {@link Shift} objects for which notifications need to be sent.
     *               If the list is null or empty, a message is printed, and no further action is taken.
     */
    @Override
    public void sendBulkShiftNotifications(List<Shift> shifts) {
        if (shifts == null || shifts.isEmpty()) {
            System.out.println("No shifts to send notifications for.");
            return;
        }
        System.out.println("--- Sending Bulk Shift Notifications ---");
        for (Shift shift : shifts) {
            if (shift != null && shift.getTeamMember() != null) {
                sendShiftNotification(shift.getTeamMember(), shift);
            } else {
                System.out.println("Skipping notification for a null shift or shift with no team member.");
            }
        }
        System.out.println("--- Bulk Shift Notifications Sent ---");
    }
}
