package com.example.shiftscheduler.model;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Objects;

/**
 * Represents a single shift in the schedule.
 * A shift has a unique ID, an assigned team member, start and end times,
 * and the day of the week it falls on.
 * This class is immutable.
 */
public class Shift {
    private final UUID shiftId;
    private final TeamMember teamMember;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final DayOfWeek dayOfWeek;

    /**
     * Constructs a new Shift.
     * The day of the week is automatically derived from the startTime.
     *
     * @param shiftId The unique identifier for the shift. Must not be null.
     * @param teamMember The team member assigned to this shift. Must not be null.
     * @param startTime The start date and time of the shift. Must not be null.
     * @param endTime The end date and time of the shift. Must not be null.
     * @throws IllegalArgumentException if endTime is before startTime.
     */
    public Shift(UUID shiftId, TeamMember teamMember, LocalDateTime startTime, LocalDateTime endTime) {
        Objects.requireNonNull(shiftId, "shiftId must not be null");
        Objects.requireNonNull(teamMember, "teamMember must not be null");
        Objects.requireNonNull(startTime, "startTime must not be null");
        Objects.requireNonNull(endTime, "endTime must not be null");
        if (endTime.isBefore(startTime)) {
            throw new IllegalArgumentException("endTime cannot be before startTime");
        }

        this.shiftId = shiftId;
        this.teamMember = teamMember;
        this.startTime = startTime;
        this.endTime = endTime;
        this.dayOfWeek = startTime.getDayOfWeek();
    }

    /**
     * Gets the unique identifier of the shift.
     * @return The UUID of the shift.
     */
    public UUID getShiftId() {
        return shiftId;
    }

    /**
     * Gets the team member assigned to this shift.
     * @return The {@link TeamMember} assigned to this shift.
     */
    public TeamMember getTeamMember() {
        return teamMember;
    }

    /**
     * Gets the start date and time of the shift.
     * @return The start {@link LocalDateTime}.
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * Gets the end date and time of the shift.
     * @return The end {@link LocalDateTime}.
     */
    public LocalDateTime getEndTime() {
        return endTime;
    }

    /**
     * Gets the day of the week this shift falls on.
     * This is derived from the shift's start time.
     * @return The {@link DayOfWeek}.
     */
    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    /**
     * Indicates whether some other object is "equal to" this one.
     * Equality is determined solely based on the {@code shiftId} field.
     *
     * @param o The reference object with which to compare.
     * @return {@code true} if this object is the same as the obj argument;
     *         {@code false} otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Shift shift = (Shift) o;
        return Objects.equals(shiftId, shift.shiftId);
    }

    /**
     * Returns a hash code value for the object.
     * The hash code is based solely on the {@code shiftId} field.
     *
     * @return A hash code value for this object.
     */
    @Override
    public int hashCode() {
        return Objects.hash(shiftId);
    }

    /**
     * Returns a string representation of the shift.
     *
     * @return A string representation including shiftId, teamMember, start/end times, and dayOfWeek.
     */
    @Override
    public String toString() {
        return "Shift{" +
                "shiftId=" + shiftId +
                ", teamMember=" + teamMember +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", dayOfWeek=" + dayOfWeek +
                '}';
    }
}
