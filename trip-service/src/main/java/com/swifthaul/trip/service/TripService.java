package com.swifthaul.trip.service;

import com.swifthaul.trip.domain.*;
import com.swifthaul.trip.messaging.ServiceDueMessage;
import com.swifthaul.trip.messaging.TripCompletedMessage;
import com.swifthaul.trip.messaging.TripEventPublisher;
import com.swifthaul.trip.repository.DriverRepository;
import com.swifthaul.trip.repository.RouteRepository;
import com.swifthaul.trip.repository.TripRepository;
import com.swifthaul.trip.repository.VehicleRepository;
import com.swifthaul.trip.web.dto.TripResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;


@Service
public class TripService {

    private final TripRepository tripRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final RouteRepository routeRepository;
    private final TripEventPublisher tripEventPublisher;

    public TripService(TripRepository tripRepository, VehicleRepository vehicleRepository, DriverRepository driverRepository, RouteRepository routeRepository, TripEventPublisher tripEventPublisher) {
        this.tripRepository = tripRepository;
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.routeRepository = routeRepository;
        this.tripEventPublisher = tripEventPublisher;
    }

    private void validatePlanning(
            Vehicle vehicle,
            Driver driver,
            LocalDateTime plannedStart
    ) {
        if (plannedStart == null || !plannedStart.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Planned start must be in future"
            );
        }

        if (vehicle.getStatus() == VehicleStatus.SERVICE_DUE) {
            throw new TripRuleException("Vehicle is due for service");
        }

        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new TripRuleException(
                    "Vehicle is not available for planning"
            );
        }

        if (!driver.getLicenseInfo().isValidOn(plannedStart.toLocalDate())) {
            throw new TripRuleException("Driver licence is expired on planned date");
        }
    }

    @Transactional
    public TripResponse plan(
            Long vehicleId,
            Long driverId,
            Long routeId,
            LocalDateTime plannedStart,
            String idempotencyKey
    ) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existingTrip = tripRepository.findByIdempotencyKey(idempotencyKey);

            if (existingTrip.isPresent()) {
                Trip trip = existingTrip.get();
                return TripResponse.from(trip);
            }
        }

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found"));

        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new IllegalArgumentException("Route not found"));

        validatePlanning(vehicle, driver, plannedStart);

        String temporaryReference = "TMP-" + UUID.randomUUID();

        Trip trip = new Trip(
                temporaryReference,
                vehicle,
                driver,
                route,
                plannedStart,
                idempotencyKey
        );

        trip =  tripRepository.save(trip);

        String finalReference = String.format(
                "TR-%04d", trip.getId()
        );

        trip.setTripReference(finalReference);

        Trip savedTrip =  tripRepository.save(trip);

        log.info("trip.planned: tripReference={}, vehicleId={},driverId={}",
                trip.getTripReference(),
                vehicleId,
                driverId
                );

        return TripResponse.from(savedTrip);
    }

    @Transactional
    public TripResponse start(Long tripId) {

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found"));

        if (trip.getStatus() != TripStatus.PLANNED) {
            throw new TripRuleException("Only planned trips can be start");
        }

        Vehicle vehicle = trip.getVehicle();

        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new TripRuleException(
                    "Vehicle is not available");
        }

        boolean driverAlreadyOnTrip = tripRepository.existsByDriverIdAndStatus(
                trip.getDriver().getId(),
                TripStatus.STARTED
        );

        if (driverAlreadyOnTrip) {
            throw new TripRuleException("Driver already has an active trip");
        }

        trip.start();
        trip =  tripRepository.save(trip);

        log.info("trip.started: tripReference={}, vehicleId={}, driverId={}",
                trip.getTripReference(),
                trip.getVehicle().getId(),
                trip.getDriver().getId());

        return TripResponse.from(trip);
    }

    //In complete we have publishing event to JMS
    @Transactional
    public TripResponse complete(Long tripId, Long endOdometer) {

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found"));

        if (trip.getStatus() != TripStatus.STARTED) {
            throw new TripRuleException("Only started trips can be complete");
        }

        if (endOdometer == null || endOdometer < trip.getStartOdometer()) {
            throw new TripRuleException("Ending odometer cannot be less than starting odometer");
        }

        trip.complete(endOdometer);

        tripRepository.save(trip);

        log.info("trip.completed: tripReference={}, vehicleId={}, distanceKm={}",
                trip.getTripReference(),
                trip.getVehicle().getId(),
                trip.getDistanceKm());

        TripCompletedMessage event = new TripCompletedMessage(
                UUID.randomUUID().toString(),
                trip.getId(),
                trip.getVehicle().getId(),
                trip.getVehicle().getRegistration(),
                trip.getDistanceKm(),
                trip.getActualEnd()
        );

        System.out.println("Event: " + event);

        tripEventPublisher.publishTripCompleted(event);

        return TripResponse.from(trip);
    }

    @Transactional
    public TripResponse cancel(Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found"));

        if (trip.getStatus() != TripStatus.PLANNED &&
                trip.getStatus() != TripStatus.STARTED) {
            throw new TripRuleException("Only planned or started trips can be cancel");
        }

        trip.cancel();

        Trip save = tripRepository.save(trip);
        return TripResponse.from(save);
    }

    private static final Logger log =  LoggerFactory.getLogger(TripService.class);

    @Transactional
    public void handleServiceDue(ServiceDueMessage message) {
        var vehicleOptional = vehicleRepository.findById(message.vehicleId());

        if(vehicleOptional.isEmpty()) {
            log.warn("Ignoring ServiceDue message. Vehicle not found: {}",
                    message.vehicleId());
            return;
        }

        Vehicle vehicle = vehicleOptional.get();

        if(!vehicle.markServiceDue()){
            log.warn("Vehicle is already SERVICE_DUE: {}",
                    message.vehicleId());
            return;
        }

        vehicleRepository.save(vehicle);

        log.info("Vehicle {} marked as SERVICE_DUE. Due at {} km",
                message.registration(), message.dueAtKm());
    }

    @Transactional(readOnly = true)
    public TripResponse getTripById(Long tripId){
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new TripNotFoundException("Trip not found"));

        return TripResponse.from(trip);
    }

    @Transactional(readOnly = true)
    public Page<TripResponse> searchTrips(
            TripStatus status,
            Long vehicleId,
            Pageable pageable
    ){
        return tripRepository.searchTrips(status, vehicleId, pageable)
                .map(TripResponse::from);
    }


}

