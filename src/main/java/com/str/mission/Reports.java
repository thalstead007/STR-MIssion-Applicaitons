package com.str.mission;

import java.time.LocalDate;
import java.util.List;

public record Reports(Report mondayBrief, Report flightInfo, Report dailyAgenda,
                      Report currency, Report fridayStatus) {
    public record Report(LocalDate date, List<ReportItem> items) {}
}
