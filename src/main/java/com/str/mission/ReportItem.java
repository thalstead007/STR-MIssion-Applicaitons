package com.str.mission;

import java.time.LocalDate;

public record ReportItem(long id, String task, LocalDate inputDate, LocalDate dueDate,
                         Category category, Status status) {
    public enum Category { TASK, FLIGHT, CURRENCY }
    public enum Status { COMPLETE, OVERDUE, INCOMPLETE, UPCOMING }
}
