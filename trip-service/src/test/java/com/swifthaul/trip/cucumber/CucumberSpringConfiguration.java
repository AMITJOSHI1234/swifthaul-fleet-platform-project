package com.swifthaul.trip.cucumber;

import com.swifthaul.trip.TripServiceApplication;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@CucumberContextConfiguration
@SpringBootTest(classes = TripServiceApplication.class)
@ActiveProfiles("test")
public class CucumberSpringConfiguration {
}
