package com.str.mission;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public record ReportView(String key, String title, String date, List<Group> groups) {
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.US);

    public record Group(String title, List<ReportItem> items) {}

    public int total() {
        return groups.stream().mapToInt(group -> group.items().size()).sum();
    }

    private static ReportView single(String key, String title, Reports.Report report) {
        return new ReportView(key, title, report.date().format(DATE), List.of(new Group("", report.items())));
    }

    public static List<ReportView> from(Reports reports) {
        var agenda = reports.dailyAgenda();
        var friday = reports.fridayStatus();
        return List.of(
                single("monday-brief", "Monday Brief", reports.mondayBrief()),
                single("flight-info", "Flight Info", reports.flightInfo()),
                new ReportView("daily-agenda", "Daily Agenda", agenda.date().format(DATE), List.of(
                        new Group("Overdue Tasks", agenda.overdueTasks()),
                        new Group("Today's Tasks", agenda.todaysTasks()),
                        new Group("Today's Flights", agenda.todaysFlights()),
                        new Group("Upcoming Tasks", agenda.upcomingTasks()),
                        new Group("Overdue Currency Requirements", agenda.overdueCurrency()),
                        new Group("Today's Currency Requirements", agenda.todaysCurrency()),
                        new Group("Upcoming Currency Requirements", agenda.upcomingCurrency()))),
                single("currency", "Currency", reports.currency()),
                new ReportView("friday-status", "Friday Status", friday.date().format(DATE), List.of(
                        new Group("Completed", friday.completed()),
                        new Group("Incomplete", friday.incomplete()))));
    }
}
