package com.jobtracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartJobTrackerBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartJobTrackerBackendApplication.class, args);
    }
}
