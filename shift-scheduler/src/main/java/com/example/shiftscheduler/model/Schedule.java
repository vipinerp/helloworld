package com.example.shiftscheduler.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a weekly schedule, containing a list of shifts for a specific week.
 * The week is identified by its start date (typically a Monday).
 */
public class Schedule {
    private final LocalDate weekStartDate;
    private final List<Shift> shifts;

    /**
     * Constructs a new Schedule with a given start date and an initial list of shifts.
     * The provided list of shifts is defensively copied.
     *
     * @param weekStartDate The start date of the week for this schedule. Must not be null.
     * @param shifts A list of {@link Shift} objects to initialize the schedule. Must not be null;
     *               can be empty. The list itself is copied.
     */
    public Schedule(LocalDate weekStartDate, List<Shift> shifts) {
        Objects.requireNonNull(weekStartDate, "weekStartDate must not be null");
        Objects.requireNonNull(shifts, "shifts list must not be null");
        this.weekStartDate = weekStartDate;
        this.shifts = new ArrayList<>(shifts); // Create a mutable copy
    }

    /**
     * Constructs a new Schedule with a given start date and an empty list of shifts.
     *
     * @param weekStartDate The start date of the week for this schedule. Must not be null.
     */
    public Schedule(LocalDate weekStartDate) {
        Objects.requireNonNull(weekStartDate, "weekStartDate must not be null");
        this.weekStartDate = weekStartDate;
        this.shifts = new ArrayList<>();
    }

    /**
     * Gets the start date of the week for this schedule.
     * @return The {@link LocalDate} representing the week's start date.
     */
    public LocalDate getWeekStartDate() {
        return weekStartDate;
    }

    /**
     * Gets a list of all shifts in this schedule.
     * Returns a defensive copy of the internal list to maintain encapsulation.
     *
     * @return A new {@link List} containing all {@link Shift} objects in this schedule.
     */
    public List<Shift> getShifts() {
        return new ArrayList<>(shifts); // Return a copy to maintain encapsulation
    }

    /**
     * Adds a shift to this schedule.
     *
     * @param shift The {@link Shift} to add. Must not be null.
     */
    public void addShift(Shift shift) {
        Objects.requireNonNull(shift, "shift to be added must not be null");
        this.shifts.add(shift);
    }

    /**
     * Returns a string representation of the schedule.
     *
     * @return A string representation including the week start date and the list of shifts.
     */
    @Override
    public String toString() {
        return "Schedule{" +
                "weekStartDate=" + weekStartDate +
                ", shifts=" + shifts +
                '}';
    }
}
