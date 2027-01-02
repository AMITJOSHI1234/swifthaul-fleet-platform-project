package com.swifthaul.trip.cucumber.steps;

import com.swifthaul.trip.domain.*;
import com.swifthaul.trip.repository.DriverRepository;
import com.swifthaul.trip.repository.RouteRepository;
import com.swifthaul.trip.repository.TripRepository;
import com.swifthaul.trip.repository.VehicleRepository;
import com.swifthaul.trip.service.TripRuleException;
import com.swifthaul.trip.service.TripService;
import com.swifthaul.trip.web.dto.TripResponse;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class TripStepDefinitions {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private TripService tripService;

    private Vehicle vehicle;
    private Driver driver;
    private Route route;
    private TripResponse response;

    @Given("a vehicle is available")
    public void aVehicleIsAvailable() {
        vehicle = new Vehicle(
                "MP04CUCUMBER01",
                VehicleType.TRUCK,
                45000L
        );

        vehicle = vehicleRepository.saveAndFlush(vehicle);
    }

    @And("a driver has a valid licence")
    public void aDriverHasAValidLicence() {
        driver = new Driver(
                "Cucumber Test Driver",
                new LicenseInfo(
                        "CUCUMBERDL001",
                        "HEAVY",
                        LocalDate.now().plusYears(2)
                )
        );

        driver = driverRepository.saveAndFlush(driver);
    }

    @And("a route exists")
    public void aRouteExists() {
        route =  new Route("Bhopal to Indore ");
        route = routeRepository.saveAndFlush(route);
    }

    @When("I plan a trip")
    public void iPlanaTrip() {
        response = tripService.plan(
                vehicle.getId(),
                driver.getId(),
                route.getId(),
                LocalDateTime.now().plusDays(1),
                "cucumber-plan-001"
        );
    }

    @Then("the trip should be created successfully")
    public void theTripShouldBeCreatedSuccessfully() {
        assertNotNull(response);
        assertNotNull(response.id());
        assertTrue(response.tripReference().startsWith("TR-"));

        Trip savedTrip = tripRepository.findById(response.id())
                .orElseThrow();

        assertEquals(
                "cucumber-plan-001",
                savedTrip.getIdempotencyKey()
        );
    }

    @And("the trip status should be PLANNED")
    public void theTripStatusShouldBePlanned() {
        assertEquals(TripStatus.PLANNED, response.status());
    }

    @Given("a vehicle is unavailable")
    public void aVehicleIsUnavailable() {
        vehicle = new Vehicle(
                "MP04CUCUMBER02",
                VehicleType.TRUCK,
                45000L
        );

        vehicle.setStatus(VehicleStatus.ON_TRIP);

        vehicle = vehicleRepository.saveAndFlush(vehicle);
    }

    @Then("trip planning should fail")
    public void tripPlanningShouldFail() {
        assertThrows(
                RuntimeException.class,
                () -> tripService.plan(
                        vehicle.getId(),
                        driver.getId(),
                        route.getId(),
                        LocalDateTime.now().plusDays(1),
                        "cucumber-plan-002"
                )
        );
    }




}
