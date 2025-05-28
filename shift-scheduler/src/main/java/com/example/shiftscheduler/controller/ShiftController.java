package com.example.shiftscheduler.controller;

import com.example.shiftscheduler.model.Shift;
import com.example.shiftscheduler.model.TeamMember;
import com.example.shiftscheduler.service.NotificationService;
import com.example.shiftscheduler.service.ShiftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

/**
 * Spring MVC Controller for handling web requests related to shift schedules.
 * Provides endpoints for viewing the weekly schedule and exporting it to CSV.
 */
@Controller
public class ShiftController {

    private final ShiftService shiftService;
    private final NotificationService notificationService;
    private static final DateTimeFormatter CSV_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter CSV_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Constructs a new ShiftController with the necessary services.
     *
     * @param shiftService The service for generating shifts.
     * @param notificationService The service for sending notifications.
     */
    @Autowired
    public ShiftController(ShiftService shiftService, NotificationService notificationService) {
        this.shiftService = shiftService;
        this.notificationService = notificationService;
    }

    /**
     * Handles requests to view the weekly shift schedule.
     * Generates the schedule for the current week (starting on Monday), sends notifications,
     * and prepares the data for display in the "schedule-view" template.
     *
     * @param model The Spring MVC {@link Model} to which schedule data is added.
     * @return The name of the Thymeleaf template to render ("schedule-view").
     */
    @GetMapping("/schedule")
    public String viewSchedule(Model model) {
        // Get the start of the current week (Monday)
        LocalDate today = LocalDate.now();
        LocalDate weekStartDate = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        // 1. Select weekend workers
        Set<TeamMember> weekendWorkers = shiftService.selectWeekendWorkers();

        // 2. Generate weekend shifts (this will also update weekendCounts in ShiftService)
        List<Shift> weekendShifts = shiftService.generateWeekendShifts(weekStartDate, weekendWorkers);

        // 3. Generate weekday shifts
        List<Shift> weekdayShifts = shiftService.generateWeekdayShifts(weekStartDate, weekendWorkers);

        // 4. Combine all shifts
        List<Shift> allShifts = new ArrayList<>();
        allShifts.addAll(weekdayShifts);
        allShifts.addAll(weekendShifts);

        // Sort shifts by start time for better display
        allShifts.sort((s1, s2) -> s1.getStartTime().compareTo(s2.getStartTime()));
        
        // Group shifts by day for the view
        Map<LocalDate, List<Shift>> shiftsByDay = allShifts.stream()
                .collect(Collectors.groupingBy(shift -> shift.getStartTime().toLocalDate()));

        // 5. Send notifications (placeholder)
        notificationService.sendBulkShiftNotifications(allShifts);

        model.addAttribute("shiftsByDay", shiftsByDay);
        model.addAttribute("weekStartDate", weekStartDate);
        model.addAttribute("weekendCounts", shiftService.getWeekendCounts()); // Get updated counts

        return "schedule-view"; // Name of the Thymeleaf template
    }

    /**
     * Handles requests to export the current week's shift schedule as a CSV file.
     * Generates the schedule data, formats it into CSV, and returns it as a downloadable file.
     * The weekend duty counts used for generating this schedule are based on the state
     * at the time of the request (which might differ slightly from the `/schedule` view if multiple
     * calls are made without restarting the app, as `weekendCounts` get updated).
     *
     * @return A {@link ResponseEntity} containing the CSV data as a string and appropriate
     *         HTTP headers to trigger a file download named "schedule.csv".
     */
    @GetMapping("/schedule/export/csv")
    public ResponseEntity<String> exportScheduleCsv() {
        LocalDate today = LocalDate.now();
        LocalDate weekStartDate = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        Set<TeamMember> weekendWorkers = shiftService.selectWeekendWorkers();
        List<Shift> weekendShifts = shiftService.generateWeekendShifts(weekStartDate, weekendWorkers);
        List<Shift> weekdayShifts = shiftService.generateWeekdayShifts(weekStartDate, weekendWorkers);

        List<Shift> allShifts = new ArrayList<>();
        allShifts.addAll(weekdayShifts);
        allShifts.addAll(weekendShifts);
        allShifts.sort(Comparator.comparing(Shift::getStartTime));

        StringBuilder csvContent = new StringBuilder();
        // Header row
        csvContent.append("Date,DayOfWeek,StartTime,EndTime,MemberName,MemberRole\n");

        // Data rows
        for (Shift shift : allShifts) {
            csvContent.append(shift.getStartTime().toLocalDate().format(CSV_DATE_FORMATTER)).append(",");
            csvContent.append(shift.getDayOfWeek()).append(",");
            csvContent.append(shift.getStartTime().toLocalTime().format(CSV_TIME_FORMATTER)).append(",");
            csvContent.append(shift.getEndTime().toLocalTime().format(CSV_TIME_FORMATTER)).append(",");
            csvContent.append("\"").append(shift.getTeamMember().getName().replace("\"", "\"\"")).append("\","); // Escape quotes in name
            csvContent.append(shift.getTeamMember().getRole()).append("\n");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=schedule.csv");
        headers.add(HttpHeaders.CONTENT_TYPE, "text/csv; charset=UTF-8");

        return ResponseEntity.ok()
                .headers(headers)
                .body(csvContent.toString());
    }
}
