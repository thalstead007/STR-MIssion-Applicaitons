package com.str.mission;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class MissionDataInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(MissionDataInitializer.class);
    private static final String CSV = "data/mission-items.csv";
    private static final List<String> HEADER = List.of("task", "input_date", "due_date", "status", "category");

    private final MissionItemRepository items;
    private final TransactionTemplate transaction;

    public MissionDataInitializer(MissionItemRepository items, TransactionTemplate transaction) {
        this.items = items;
        this.transaction = transaction;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        List<CSVRecord> records;
        var format = CSVFormat.RFC4180.builder().setHeader().get();
        try (var reader = new InputStreamReader(new ClassPathResource(CSV).getInputStream(), StandardCharsets.UTF_8);
             var parser = format.parse(reader)) {
            if (!parser.getHeaderNames().equals(HEADER)) {
                throw new IllegalStateException("Invalid header in " + CSV);
            }
            records = parser.getRecords();
        }
        if (records.isEmpty()) {
            throw new IllegalStateException("No mission items in " + CSV);
        }

        int count = transaction.execute(tx -> {
            for (CSVRecord record : records) {
                try {
                    importRow(record);
                } catch (RuntimeException e) {
                    throw new IllegalStateException("Failed to import " + CSV + " record " + record.getRecordNumber(), e);
                }
            }
            int total = items.count();
            if (total != records.size()) {
                throw new IllegalStateException("Expected " + records.size() + " mission items, found " + total);
            }
            return total;
        });
        log.info("Imported {} mission items", count);
    }

    private void importRow(CSVRecord record) {
        if (!record.isConsistent() || record.get("task").isBlank()) {
            throw new IllegalArgumentException("Expected five fields and a nonblank task");
        }
        String status = record.get("status");
        items.insert(record.get("task"), LocalDate.parse(record.get("input_date")),
                LocalDate.parse(record.get("due_date")), status.isBlank() ? null : status, record.get("category"));
    }
}
