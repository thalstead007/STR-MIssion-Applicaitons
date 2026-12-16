package com.str.mission;

import java.time.LocalDate;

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
}
