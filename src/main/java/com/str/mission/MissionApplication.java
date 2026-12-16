package com.str.mission;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@SpringBootApplication
@Controller
public class MissionApplication {
    private static final String GREETING = "Hello World";
    private static final LocalDate DEMO_DATE = LocalDate.of(2026, 12, 23);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.US);

    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--mode=cli")) {
            System.out.println(GREETING);
            return;
        }
        SpringApplication.run(MissionApplication.class, args);
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("greeting", GREETING);
        model.addAttribute("date", DEMO_DATE.format(DATE_FORMAT));
        model.addAttribute("monday", DEMO_DATE.with(DayOfWeek.MONDAY).format(DATE_FORMAT));
        model.addAttribute("friday", DEMO_DATE.with(DayOfWeek.FRIDAY).format(DATE_FORMAT));
        return "dashboard";
    }
}
