package com.example.shiftscheduler.service;

import com.example.shiftscheduler.model.Shift;
import com.example.shiftscheduler.model.TeamMember;

import java.util.List;

/**
 * Interface for services that handle sending notifications to team members.
 * This allows for different notification mechanisms (e.g., console, email, SMS)
 * to be implemented and swapped as needed.
 */
public interface NotificationService {

    /**
     * Sends a single shift notification to a specific team member.
     *
     * @param member The {@link TeamMember} to notify.
     * @param shift The {@link Shift} details to include in the notification.
     */
    void sendShiftNotification(TeamMember member, Shift shift);

    /**
     * Sends notifications for a list of shifts, typically to the members assigned to those shifts.
     *
     * @param shifts A list of {@link Shift} objects for which notifications need to be sent.
     *               Each shift should contain the assigned team member.
     */
    void sendBulkShiftNotifications(List<Shift> shifts);
}
