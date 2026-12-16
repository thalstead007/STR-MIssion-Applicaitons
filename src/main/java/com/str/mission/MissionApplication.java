package com.str.mission;

import java.util.Arrays;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MissionApplication {
    static final String GREETING = "Hello World";

    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--mode=cli")) {
            SpringApplication app = new SpringApplication(MissionApplication.class);
            app.setWebApplicationType(WebApplicationType.NONE);
            try (var context = app.run(args)) {
                System.out.println(GREETING);
            }
            return;
        }
        SpringApplication.run(MissionApplication.class, args);
    }
}
