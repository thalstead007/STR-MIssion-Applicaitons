package com.str.mission;

import java.util.Arrays;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class MissionApplication {
    private static final String GREETING = "Hello World";

    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--mode=cli")) {
            System.out.println(GREETING);
            return;
        }
        SpringApplication.run(MissionApplication.class, args);
    }

    @GetMapping("/")
    public String hello() {
        return GREETING;
    }
}
