package com.str.mission;

import java.io.IOException;
import java.util.Arrays;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MissionApplication {
    public static void main(String[] args) throws IOException {
        if (Arrays.asList(args).contains("--mode=cli")) {
            SpringApplication app = new SpringApplication(MissionApplication.class);
            app.setWebApplicationType(WebApplicationType.NONE);
            try (var context = app.run(args)) {
                Reports reports = context.getBean(ReportService.class).generate();
                TextReportWriter.write(ReportView.from(reports));
            }
            return;
        }
        SpringApplication.run(MissionApplication.class, args);
    }
}
