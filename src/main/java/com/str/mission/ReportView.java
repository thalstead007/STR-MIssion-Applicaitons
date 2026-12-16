package com.str.mission;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.str.mission.ReportItem.Status.*;

public record ReportView(String key, String title, String date, List<Section> sections) {
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.US);
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("MM/dd", Locale.US);

    public record Section(String title, List<Group> groups) {}
    public record Group(String title, List<Row> rows) {}
    public record Row(ReportItem item, String prefix, String indicator) {}

    public static List<ReportView> from(Reports reports) {
        return List.of(
                weekly("monday-brief", "Monday Brief", reports.mondayBrief()),
                category("flight-info", "Flight Info", reports.flightInfo()),
                agenda(reports.dailyAgenda()),
                category("currency", "Currency", reports.currency()),
                weekly("friday-status", "Friday Status", reports.fridayStatus()));
    }

    private static ReportView weekly(String key, String title, Reports.Report report) {
        return new ReportView(key, title, report.date().format(DATE),
                List.of(new Section("", byDate(report.items()))));
    }

    private static ReportView category(String key, String title, Reports.Report report) {
        var today = new ArrayList<Row>();
        var upcoming = new ArrayList<Row>();
        for (var item : report.items()) {
            if (item.dueDate().equals(report.date())) {
                today.add(new Row(item, "", ""));
            } else {
                upcoming.add(new Row(item, item.dueDate().format(SHORT_DATE) + " \u2014 ", ""));
            }
        }
        return new ReportView(key, title, report.date().format(DATE), List.of(
                new Section("", List.of(new Group("", today))),
                new Section("Upcoming", List.of(new Group("", upcoming)))));
    }

    private static ReportView agenda(Reports.Report report) {
        LocalDate date = report.date();
        var overdue = new ArrayList<Row>();
        var today = new ArrayList<ReportItem>();
        var upcoming = new ArrayList<ReportItem>();
        for (var item : report.items()) {
            if (item.dueDate().isBefore(date)) {
                overdue.add(row(item, item.dueDate().format(SHORT_DATE) + " | " + item.category() + " | "));
            } else if (item.dueDate().equals(date)) {
                today.add(item);
            } else {
                upcoming.add(item);
            }
        }
        var groups = group(today, item -> item.status() == COMPLETE ? "Completed" : item.category().name(),
                item -> item.status() == COMPLETE ? item.category() + " | " : "");
        return new ReportView("daily-agenda", "Daily Agenda", date.format(DATE), List.of(
                new Section("Overdue", List.of(new Group("", overdue))),
                new Section("Today", groups),
                new Section("Upcoming", byDate(upcoming))));
    }

    private static List<Group> byDate(List<ReportItem> items) {
        return group(items, item -> item.dueDate().format(SHORT_DATE), item -> "");
    }

    private static List<Group> group(List<ReportItem> items, Function<ReportItem, String> heading,
                                     Function<ReportItem, String> prefix) {
        var grouped = items.stream().collect(Collectors.groupingBy(heading, LinkedHashMap::new,
                Collectors.mapping(item -> row(item, prefix.apply(item)), Collectors.toList())));
        return grouped.entrySet().stream().map(entry -> new Group(entry.getKey(), entry.getValue())).toList();
    }

    private static Row row(ReportItem item, String prefix) {
        String indicator = switch (item.status()) {
            case COMPLETE -> "Complete";
            case OVERDUE -> "Overdue";
            default -> "";
        };
        return new Row(item, prefix, indicator);
    }
}
