package com.swifthaul.trip.service;

import com.swifthaul.trip.domain.*;
import com.swifthaul.trip.repository.DriverRepository;
import com.swifthaul.trip.repository.RouteRepository;
import com.swifthaul.trip.repository.TripRepository;
import com.swifthaul.trip.repository.VehicleRepository;
import com.swifthaul.trip.web.dto.TripResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class TripServiceIntegrationTest {

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private VehicleRepository  vehicleRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private TripService tripService;

    @Test
    void shouldSaveAndRetrieveTripFromDatabase(){

        Vehicle vehicle = new Vehicle(
                "MP04XY9876",
                VehicleType.TRUCK,
                45000L
        );

        vehicle = vehicleRepository.saveAndFlush(vehicle);

        Driver driver = new Driver(
                "Integration Test Driver",
                new LicenseInfo(
                        "TESTDL123456",
                        "HEAVY",
                        LocalDate.now().plusYears(2)
                )
        );

        driver = driverRepository.saveAndFlush(driver);

        Route route = new Route("Bhopal to Indore");

        route = routeRepository.saveAndFlush(route);

        Trip trip = new Trip(
                "TR-TEST-001",
                vehicle,
                driver,
                route,
                LocalDateTime.now().plusDays(1),
                "integration-test-key-001"
        );

        Trip savedTrip = tripRepository.saveAndFlush(trip);

        Trip retrievedTrip = tripRepository
                .findById(savedTrip.getId())
                .orElseThrow();

        assertNotNull(retrievedTrip.getId());
        assertEquals("TR-TEST-001", retrievedTrip.getTripReference());
        assertEquals(TripStatus.PLANNED, retrievedTrip.getStatus());
        assertEquals("MP04XY9876",retrievedTrip.getVehicle().getRegistration());
        assertEquals("Integration Test Driver", retrievedTrip.getDriver().getName());
        assertEquals("Bhopal to Indore", retrievedTrip.getRoute().getName());
    }

    @Test
    void shouldPlanTripSuccessfully(){
        Vehicle vehicle = new Vehicle(
                "MP04AB5678",
                VehicleType.TRUCK,
                50000L
        );

        vehicle = vehicleRepository.saveAndFlush(vehicle);

        Driver driver = new Driver(
                "Integration Driver",
                new LicenseInfo(
                        "DL987654321",
                        "HEAVY",
                        LocalDate.now().plusYears(2)
                )
        );

        driver = driverRepository.saveAndFlush(driver);

        Route route = new Route("Bhopal to Indore");
        route = routeRepository.saveAndFlush(route);

        TripResponse response = tripService.plan(
                vehicle.getId(),
                driver.getId(),
                route.getId(),
                LocalDateTime.now().plusDays(1),
                "integration-plan-001"
        );

        assertNotNull(response);
        assertNotNull(response.id());

        assertTrue(response.tripReference().startsWith("TR-"));
        assertEquals(TripStatus.PLANNED, response.status());
        assertEquals("MP04AB5678",response.vehicleRegistration());
        assertEquals("Integration Driver",response.driverName());

        Trip savedTrip = tripRepository.findById(response.id())
                .orElseThrow();

        assertEquals("integration-plan-001",
                savedTrip.getIdempotencyKey());
    }
}
