package com.str.mission;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DashboardController {
    private final ReportService service;

    public DashboardController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String dashboard(@RequestParam(name = "date", required = false) String date, Model model) {
        Reports reports = service.generate(date);
        model.addAttribute("reports", ReportView.from(reports));
        model.addAttribute("date", reports.dailyAgenda().date().format(ReportView.DATE));
        return "dashboard";
    }
}
