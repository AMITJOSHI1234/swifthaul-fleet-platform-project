package com.swifthaul.trip.service;

import com.swifthaul.trip.repository.DriverRepository;
import com.swifthaul.trip.web.dto.DriverResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly=true)
public class DriverService {

    private final DriverRepository driverRepository;

    public DriverService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public List<DriverResponse> getAllDrivers(){
        return driverRepository.findAll()
                .stream()
                .map(DriverResponse::from)
                .toList();
    }
}
