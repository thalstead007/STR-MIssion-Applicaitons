package com.str.mission;

import static com.str.mission.ReportItem.Category.*;
import static com.str.mission.ReportItem.Status.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Service;

import com.str.mission.ReportItem.Category;
import com.str.mission.ReportItem.Status;

@Service
public class ReportService {
    private final MissionItemRepository repository;
    private final LocalDate startupDate;

    public ReportService(MissionItemRepository repository, ApplicationArguments args) {
        this.repository = repository;
        var dates = args.getOptionValues("date");
        startupDate = dates != null && dates.size() == 1 ? parseDate(dates.getFirst()) : null;
    }

    private static LocalDate parseDate(String value) {
        if (value == null || value.length() != 10) return null;
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException invalidDate) {
            return null;
        }
    }

    public Reports generate() {
        return generate(null);
    }

    public Reports generate(String date) {
        LocalDate override = parseDate(date);
        LocalDate today = override != null ? override : startupDate != null ? startupDate : LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate friday = today.with(DayOfWeek.FRIDAY);
        // Keep earlier unfinished items for the agenda only. SQL already limits dates through Friday.
        var items = repository.findWeekAndEarlierUnfinished(monday, friday).stream()
                .map(item -> new ReportItem(item.id(), item.task(), item.inputDate(), item.dueDate(),
                        item.category(), displayStatus(item, today)))
                .toList();
        var week = items.stream().filter(item -> !item.dueDate().isBefore(monday)).toList();

        var priority = Comparator.comparing(ReportItem::dueDate)
                .thenComparing(item -> item.status() == COMPLETE);
        var agenda = items.stream()
                .filter(item -> item.status() != COMPLETE || !item.dueDate().isBefore(today))
                // Overdue items keep ID order. Today and upcoming use category declaration order.
                .sorted(priority.thenComparing(item -> item.status() == OVERDUE || item.status() == COMPLETE
                        ? 0 : item.category().ordinal()).thenComparingLong(ReportItem::id))
                .toList();
        var remaining = week.stream().filter(item -> !item.dueDate().isBefore(today))
                .sorted(priority.thenComparingLong(ReportItem::id)).toList();

        return new Reports(
                new Reports.Report(monday, week.stream().filter(item -> item.status() != COMPLETE).toList()),
                categoryReport(today, remaining, FLIGHT),
                new Reports.Report(today, agenda),
                categoryReport(today, remaining, CURRENCY),
                new Reports.Report(friday, week.stream()
                        .filter(item -> item.status() == OVERDUE || item.status() == COMPLETE)
                        .sorted(priority.thenComparingLong(ReportItem::id)).toList()));
    }

    private static Reports.Report categoryReport(LocalDate today, List<ReportItem> items, Category category) {
        return new Reports.Report(today, items.stream().filter(item -> item.category() == category).toList());
    }

    private static Status displayStatus(MissionItemRepository.Item item, LocalDate today) {
        if (item.complete()) return COMPLETE;
        if (item.dueDate().isBefore(today)) return OVERDUE;
        if (item.dueDate().isAfter(today)) return UPCOMING;
        return INCOMPLETE;
    }
}
