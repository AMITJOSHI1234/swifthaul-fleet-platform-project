package com.swifthaul.trip.web.controller;

import com.swifthaul.trip.service.DriverService;
import com.swifthaul.trip.web.dto.DriverResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @GetMapping
    public List<DriverResponse> getAllDrivers(){
        return driverService.getAllDrivers();
    }
}
