package com.str.mission;

import static com.str.mission.ReportItem.Category.*;
import static com.str.mission.ReportItem.Status.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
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

        return new Reports(
                new Reports.Report(MONDAY, week),
                new Reports.Report(TODAY, week.stream().filter(item -> item.category() == FLIGHT).toList()),
                agenda(items),
                new Reports.Report(TODAY, week.stream().filter(item -> item.category() == CURRENCY).toList()),
                new Reports.FridayStatus(FRIDAY,
                        week.stream().filter(item -> item.status() == COMPLETE).toList(),
                        week.stream().filter(item -> item.status() != COMPLETE).toList()));
    }

    private static Status displayStatus(MissionItemRepository.Item item) {
        if (item.complete()) return COMPLETE;
        if (item.dueDate().isBefore(TODAY)) return OVERDUE;
        if (item.dueDate().isAfter(TODAY)) return UPCOMING;
        return INCOMPLETE;
    }

    private static Reports.DailyAgenda agenda(List<ReportItem> items) {
        return new Reports.DailyAgenda(TODAY,
                matching(items, TASK, OVERDUE),
                today(items, TASK),
                today(items, FLIGHT),
                matching(items, TASK, UPCOMING),
                matching(items, CURRENCY, OVERDUE),
                matching(items, CURRENCY, INCOMPLETE),
                matching(items, CURRENCY, UPCOMING));
    }

    private static List<ReportItem> today(List<ReportItem> items, Category category) {
        return items.stream().filter(item -> item.category() == category && item.dueDate().equals(TODAY)).toList();
    }

    private static List<ReportItem> matching(List<ReportItem> items, Category category, Status status) {
        return items.stream().filter(item -> item.category() == category && item.status() == status).toList();
    }
}
