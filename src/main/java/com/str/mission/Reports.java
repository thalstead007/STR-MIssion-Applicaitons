package com.str.mission;

import java.time.LocalDate;
import java.util.List;

public record Reports(Report mondayBrief, Report flightInfo, DailyAgenda dailyAgenda,
                      Report currency, FridayStatus fridayStatus) {
    public record Report(LocalDate date, List<ReportItem> items) {}

    public record DailyAgenda(LocalDate date, List<ReportItem> overdueTasks,
                              List<ReportItem> todaysTasks, List<ReportItem> todaysFlights,
                              List<ReportItem> upcomingTasks, List<ReportItem> overdueCurrency,
                              List<ReportItem> todaysCurrency, List<ReportItem> upcomingCurrency) {}

    public record FridayStatus(LocalDate date, List<ReportItem> completed, List<ReportItem> incomplete) {}
}
