package com.str.mission;

import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class MissionItemRepository {
    private final JdbcTemplate jdbc;

    public MissionItemRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(String task, LocalDate inputDate, LocalDate dueDate, String status, String category) {
        jdbc.update("""
                INSERT INTO mission_items (task, input_date, due_date, status, category)
                VALUES (?, ?, ?, ?, ?)
                """, task, inputDate, dueDate, status, category);
    }

    public int count() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM mission_items", Integer.class);
    }

    record Item(long id, String task, LocalDate inputDate, LocalDate dueDate,
                ReportItem.Category category, boolean complete) {}

    public List<Item> findWeekAndEarlierUnfinished(LocalDate start, LocalDate end) {
        return jdbc.query("""
                SELECT id, task, input_date, due_date, category, status
                FROM mission_items
                WHERE due_date <= ? AND (due_date >= ? OR status IS NULL)
                ORDER BY due_date, id
                """, (rs, row) -> new Item(rs.getLong("id"), rs.getString("task"),
                rs.getObject("input_date", LocalDate.class), rs.getObject("due_date", LocalDate.class),
                ReportItem.Category.valueOf(rs.getString("category")), "COMPLETE".equals(rs.getString("status"))),
                end, start);
    }
}
