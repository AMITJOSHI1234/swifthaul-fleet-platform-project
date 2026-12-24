package com.swifthaul.trip.web.controller;

import com.swifthaul.trip.domain.Trip;
import com.swifthaul.trip.domain.TripStatus;
import com.swifthaul.trip.service.TripService;
import com.swifthaul.trip.web.dto.CompleteTripRequest;
import com.swifthaul.trip.web.dto.PlanTripRequest;
import com.swifthaul.trip.web.dto.TripResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
@Tag(name = "Trip Management",description = "APIs for planning and managing trips")
public class TripController {

    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @Operation(
            summary = "Complete a trip",
            description = "Completes a started trip and updates the final odometer reading."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trip completed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid odometer reading"),
            @ApiResponse(responseCode = "404", description = "Trip not found"),
            @ApiResponse(responseCode = "409", description = "Trip cannot be completed due to invalid state"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/{id}/complete")
    public ResponseEntity<TripResponse> completeTrip(
            @PathVariable Long id,
            @Valid @RequestBody CompleteTripRequest request){

        TripResponse complete = tripService.complete(id, request.endOdometer());

        return ResponseEntity.ok(complete);
    }

    @Operation(
            summary = "Cancel a trip",
            description = "Cancels a trip according to the trip lifecycle rules."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trip completed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid odometer reading"),
            @ApiResponse(responseCode = "404", description = "Trip not found"),
            @ApiResponse(responseCode = "409", description = "Trip cannot be completed due to invalid state"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/{id}/cancel")
    public ResponseEntity<TripResponse> cancelTrip(@PathVariable Long id){
        TripResponse trip = tripService.cancel(id);
        return ResponseEntity.ok(trip);
    }

    @Operation(
            summary = "Plan a new trip",
            description = "Creates a new trip using vehicle, driver, route and planned start details."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Trip created successfully",headers = {
                    @Header(
                            name = "X-Request-Id",
                            description="Unique ID used to track the request"
                    )
            }),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Vehicle, driver or route not found"),
            @ApiResponse(responseCode = "409", description = "Trip cannot be planned due to business rule conflict"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    public ResponseEntity<TripResponse> planTrip(
            @Valid @RequestBody PlanTripRequest request,
            @Parameter(description = "Unique key used to prevent duplicate trip creation",example = "trip-101")
            @RequestHeader(value = "Idempotency-key",required = false) String idempotencyKey
    ){
        TripResponse trip = tripService.plan(
                request.vehicleId(),
                request.driverId(),
                request.routeId(),
                request.plannedStart(),
                idempotencyKey
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(trip);
    }

    @Operation(
            summary = "Start a trip",
            description = "Starts a previously planned trip."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trip started successfully"),
            @ApiResponse(responseCode = "404", description = "Trip not found"),
            @ApiResponse(responseCode = "409", description = "Trip cannot be started due to invalid state or business rules"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/{id}/start")
    public ResponseEntity<TripResponse> startTrip(@PathVariable Long id){
        TripResponse response = tripService.start(id);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Get trip by ID",
            description = "Retrieves the details of a particular trip."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trip retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Trip not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TripResponse> getTripById(@PathVariable Long id){
        TripResponse trip = tripService.getTripById(id);
        return ResponseEntity.ok(trip);
    }

    @Operation(
            summary = "Search trips",
            description = "Searches trips using optional status and vehicle ID filters with pagination."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trips retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid search or pagination parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<List<TripResponse>> searchTrips(
            @RequestParam(required = false)TripStatus status,
            @RequestParam(required = false)Long vehicleId,
            @PageableDefault(
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.DESC
            )Pageable pageable
            ){
        Page<TripResponse> tripResponses = tripService.searchTrips(status, vehicleId, pageable);

        return ResponseEntity.ok(tripResponses.getContent());

    }
}
