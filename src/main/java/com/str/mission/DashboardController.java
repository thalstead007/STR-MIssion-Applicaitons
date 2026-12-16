package com.str.mission;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private static final LocalDate DEMO_DATE = LocalDate.of(2026, 12, 23);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.US);

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("greeting", MissionApplication.GREETING);
        model.addAttribute("date", DEMO_DATE.format(DATE_FORMAT));
        model.addAttribute("monday", DEMO_DATE.with(DayOfWeek.MONDAY).format(DATE_FORMAT));
        model.addAttribute("friday", DEMO_DATE.with(DayOfWeek.FRIDAY).format(DATE_FORMAT));
        return "dashboard";
    }
}
