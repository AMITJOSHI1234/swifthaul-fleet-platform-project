package com.swifthaul.trip.service;

import com.swifthaul.trip.domain.*;
import com.swifthaul.trip.messaging.TripEventPublisher;
import com.swifthaul.trip.repository.DriverRepository;
import com.swifthaul.trip.repository.RouteRepository;
import com.swifthaul.trip.repository.TripRepository;
import com.swifthaul.trip.repository.VehicleRepository;
import com.swifthaul.trip.web.dto.TripResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TripServiceTest {

    @Mock
    private TripRepository tripRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private RouteRepository routeRepository;

    @Mock
    private TripEventPublisher  tripEventPublisher;

    @InjectMocks
    private TripService tripService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void planTripSuccessfully(){
        Vehicle vehicle = new Vehicle(
                "MP04AB1234",
                VehicleType.TRUCK,
                4500L
        );

        Driver driver = new Driver(
                "Rahul Sharma",
                new LicenseInfo(
                        "DL123456789",
                        "HEAVY",
                        LocalDate.now().plusYears(2)
                )
        );

        Route route = new Route("Bhopal To Indore");

        ReflectionTestUtils.setField(vehicle,"id",1L);
        ReflectionTestUtils.setField(driver,"id",1L);
        ReflectionTestUtils.setField(route,"id",1L);

        when(vehicleRepository.findById(1L))
                .thenReturn(Optional.of(vehicle));

        when(driverRepository.findById(1L))
                .thenReturn(Optional.of(driver));

        when(routeRepository.findById(1L))
                .thenReturn(Optional.of(route));

        when(tripRepository.save(any(Trip.class)))
                .thenAnswer(invocation -> {
                    Trip savedTrip = invocation.getArgument(0);

                    ReflectionTestUtils.setField(savedTrip,"id",1L);

                    return savedTrip;
                });

        TripResponse response = tripService.plan(
                1L,
                1L,
                1L,
                LocalDateTime.now().plusDays(1),
                "test-key-001"
        );

        assertNotNull(response);
        assertEquals(1L,response.id());
        assertEquals("TR-0001",response.tripReference());
        assertEquals("MP04AB1234",response.vehicleRegistration());
        assertEquals("Rahul Sharma",response.driverName());
        assertEquals("Bhopal To Indore",response.routeName());
        assertEquals(TripStatus.PLANNED,response.status());

        verify(tripRepository,times(2))
                .save(any(Trip.class));

        verify(tripEventPublisher,never()).publishTripCompleted(any());
    }

    @Test
    void planTripWithExistingIdempotencyKey(){
        String key = "test-key-001";

        Trip existingTrip = mock(Trip.class);
        Vehicle vehicle = mock(Vehicle.class);
        Driver driver = mock(Driver.class);
        LicenseInfo licenseInfo = mock(LicenseInfo.class);
        Route route = mock(Route.class);

        when(existingTrip.getVehicle()).thenReturn(vehicle);
        when(existingTrip.getDriver()).thenReturn(driver);
        when(existingTrip.getRoute()).thenReturn(route);
        when(driver.getLicenseInfo()).thenReturn(licenseInfo);

        when(existingTrip.getId()).thenReturn(1L);
        when(existingTrip.getTripReference()).thenReturn("TR-0001");

        when(tripRepository.findByIdempotencyKey(key))
                .thenReturn(Optional.of(existingTrip));

        TripResponse response = tripService.plan(
                1L,1L,1L,
                LocalDateTime.now().plusDays(1),
                key
        );

        assertEquals(1L, response.id());
        assertEquals("TR-0001",response.tripReference());

        verify(tripRepository,never()).save(any());

        verifyNoInteractions(
                vehicleRepository,
                driverRepository,
                routeRepository,
                tripEventPublisher
        );
    }

    @Test
    void planTripWithPastStartDate(){
        Vehicle vehicle = mock(Vehicle.class);
        Driver driver = mock(Driver.class);
        Route route = mock(Route.class);

        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));
        when(routeRepository.findById(1L)).thenReturn(Optional.of(route));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> tripService.plan(
                        1L,
                        1L,
                        1L,
                        LocalDateTime.now().minusDays(1),
                        "test-past-date"
                )
        );

        assertEquals( "Planned start must be in future", exception.getMessage());

        verify(tripRepository,never()).save(any());
        verifyNoInteractions(tripEventPublisher);
    }
}
