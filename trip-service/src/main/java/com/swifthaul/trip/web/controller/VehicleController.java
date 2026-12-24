package com.swifthaul.trip.web.controller;

import com.swifthaul.trip.domain.VehicleStatus;
import com.swifthaul.trip.domain.VehicleType;
import com.swifthaul.trip.service.VehicleService;
import com.swifthaul.trip.web.dto.VehicleResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("registration", "odometerKm", "type");

    @GetMapping
    public Page<VehicleResponse> searchVehicles(
            @RequestParam(required = false)VehicleType type,
            @RequestParam(required = false)VehicleStatus status,
            @PageableDefault(size = 20,sort = "registration",direction = Sort.Direction.DESC)Pageable pageable
            ){

        boolean invalidSort = pageable.getSort().stream()
                .anyMatch(order -> !ALLOWED_SORT_FIELDS.contains(order.getProperty()));

        if(invalidSort){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sorting is allowed only by registration, odometerKm, or type"
            );
        }

        Pageable limitedPageable = PageRequest.of(
                pageable.getPageNumber(),
                Math.min(pageable.getPageSize(),100),
                pageable.getSort()
        );
        return vehicleService.searchVehicles(type, status, limitedPageable);
    }
}
