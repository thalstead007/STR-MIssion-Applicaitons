package com.str.mission;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.StringJoiner;

final class TextReportWriter {
    private static final Path DIRECTORY = Path.of("/app/reports");

    static void write(List<ReportView> reports) throws IOException {
        Files.createDirectories(DIRECTORY);
        var combined = new StringJoiner("\n");
        for (ReportView report : reports) {
            String text = format(report);
            Files.writeString(DIRECTORY.resolve(report.key() + ".txt"), text);
            combined.add(text);
        }
        String output = combined.toString();
        Files.writeString(DIRECTORY.resolve("combined-report.txt"), output);
        System.out.print(output);
    }

    private static String format(ReportView report) {
        var text = new StringBuilder();
        text.append(report.title()).append(" | ").append(report.date()).append('\n');
        for (var section : report.sections()) {
            if (!section.title().isEmpty()) {
                text.append('\n').append(section.title()).append('\n');
            }
            for (var group : section.groups()) {
                if (!group.title().isEmpty()) {
                    text.append("  ").append(group.title()).append('\n');
                }
                for (var row : group.rows()) {
                    text.append(group.title().isEmpty() ? "  " : "    ");
                    text.append(row.prefix()).append(row.item().task());
                    if (!row.indicator().isEmpty()) {
                        text.append(" | ").append(row.indicator());
                    }
                    text.append('\n');
                }
            }
        }
        return text.toString();
    }
}
