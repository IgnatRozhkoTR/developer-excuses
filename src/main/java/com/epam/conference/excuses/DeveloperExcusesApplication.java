package com.epam.conference.excuses;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DeveloperExcusesApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeveloperExcusesApplication.class, args);
    }
}