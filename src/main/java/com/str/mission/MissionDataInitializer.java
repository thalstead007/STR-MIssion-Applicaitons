package com.str.mission;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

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
    private static final int EXPECTED_ROWS = 29;

    private final MissionItemRepository items;
    private final TransactionTemplate transaction;

    public MissionDataInitializer(MissionItemRepository items, TransactionTemplate transaction) {
        this.items = items;
        this.transaction = transaction;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        var lines = new ClassPathResource(CSV).getContentAsString(StandardCharsets.UTF_8).lines().toList();
        if (lines.isEmpty() || !lines.getFirst().equals("task,input_date,due_date,status,category")) {
            throw new IllegalStateException("Invalid header in " + CSV);
        }

        int count = transaction.execute(tx -> {
            for (int i = 1; i < lines.size(); i++) {
                try {
                    importRow(lines.get(i));
                } catch (RuntimeException e) {
                    throw new IllegalStateException("Failed to import " + CSV + " line " + (i + 1), e);
                }
            }
            int total = items.count();
            if (total != EXPECTED_ROWS) {
                throw new IllegalStateException("Expected " + EXPECTED_ROWS + " mission items, found " + total);
            }
            return total;
        });
        log.info("Imported {} mission items", count);
    }

    private void importRow(String line) {
        // The approved CSV contains only unquoted fields.
        String[] fields = line.split(",", -1);
        if (fields.length != 5 || fields[0].isBlank()) {
            throw new IllegalArgumentException("Expected five fields and a nonblank task");
        }
        items.insert(fields[0], LocalDate.parse(fields[1]), LocalDate.parse(fields[2]),
                fields[3].isBlank() ? null : fields[3], fields[4]);
    }
}
