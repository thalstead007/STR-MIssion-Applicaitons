package com.str.mission;

import static com.str.mission.ReportItem.Category.*;
import static com.str.mission.ReportItem.Status.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.str.mission.ReportItem.Category;
import com.str.mission.ReportItem.Status;

@Service
public class ReportService {
    static final LocalDate TODAY = LocalDate.of(2026, 12, 23);
    static final LocalDate MONDAY = TODAY.with(DayOfWeek.MONDAY);
    static final LocalDate FRIDAY = TODAY.with(DayOfWeek.FRIDAY);

    private final MissionItemRepository repository;

    public ReportService(MissionItemRepository repository) {
        this.repository = repository;
    }

    public Reports generate() {
        // Keep earlier unfinished items for the agenda only. SQL already limits dates through Friday.
        var items = repository.findWeekAndEarlierUnfinished(MONDAY, FRIDAY).stream()
                .map(item -> new ReportItem(item.id(), item.task(), item.inputDate(), item.dueDate(),
                        item.category(), displayStatus(item)))
                .toList();
        var week = items.stream().filter(item -> !item.dueDate().isBefore(MONDAY)).toList();

        var priority = Comparator.comparing(ReportItem::dueDate)
                .thenComparing(item -> item.status() == COMPLETE);
        var agenda = items.stream()
                .filter(item -> item.status() != COMPLETE || !item.dueDate().isBefore(TODAY))
                // Overdue items keep ID order. Today and upcoming use category declaration order.
                .sorted(priority.thenComparing(item -> item.status() == OVERDUE || item.status() == COMPLETE
                        ? 0 : item.category().ordinal()).thenComparingLong(ReportItem::id))
                .toList();
        var remaining = week.stream().filter(item -> !item.dueDate().isBefore(TODAY))
                .sorted(priority.thenComparingLong(ReportItem::id)).toList();

        return new Reports(
                new Reports.Report(MONDAY, week.stream().filter(item -> item.status() != COMPLETE).toList()),
                categoryReport(remaining, FLIGHT),
                new Reports.Report(TODAY, agenda),
                categoryReport(remaining, CURRENCY),
                new Reports.Report(FRIDAY, week.stream()
                        .filter(item -> item.status() == OVERDUE || item.status() == COMPLETE)
                        .sorted(priority.thenComparingLong(ReportItem::id)).toList()));
    }

    private static Reports.Report categoryReport(List<ReportItem> items, Category category) {
        return new Reports.Report(TODAY, items.stream().filter(item -> item.category() == category).toList());
    }

    private static Status displayStatus(MissionItemRepository.Item item) {
        if (item.complete()) return COMPLETE;
        if (item.dueDate().isBefore(TODAY)) return OVERDUE;
        if (item.dueDate().isAfter(TODAY)) return UPCOMING;
        return INCOMPLETE;
    }
}
