package com.str.mission;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.US);

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("greeting", MissionApplication.GREETING);
        model.addAttribute("date", ReportService.TODAY.format(DATE_FORMAT));
        model.addAttribute("monday", ReportService.MONDAY.format(DATE_FORMAT));
        model.addAttribute("friday", ReportService.FRIDAY.format(DATE_FORMAT));
        return "dashboard";
    }
}
