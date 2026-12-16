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
        text.append("Reporting week: ").append(ReportService.MONDAY).append(" through ")
                .append(ReportService.FRIDAY).append('\n');
        for (var group : report.groups()) {
            text.append('\n');
            if (!group.title().isEmpty()) {
                text.append(group.title()).append(" (").append(group.items().size()).append(")\n");
            }
            for (var item : group.items()) {
                text.append(item.dueDate()).append(" | ").append(item.category()).append(" | ")
                        .append(item.status()).append(" | ").append(item.task()).append('\n');
            }
        }
        return text.append("\nTotal: ").append(report.total()).append('\n').toString();
    }
}
