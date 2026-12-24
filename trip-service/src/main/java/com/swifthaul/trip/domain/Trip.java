package com.swifthaul.trip.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "trips",
        indexes = {
                @Index(
                        name = "idx_trip_vehicle_status",
                        columnList = "vehicle_id,status"
                ),
                @Index(
                        name = "idx_trip_driver_status",
                        columnList = "driver_id,status"
                )
        }
)
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference", nullable = false,unique = true,length = 50)
    private String tripReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id",nullable = false)
    private Driver driver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripStatus status = TripStatus.PLANNED;

    @Column(nullable = false)
    private LocalDateTime plannedStart;

    private LocalDateTime actualStart;
    private LocalDateTime actualEnd;

    private Long startOdometer;
    private Long endOdometer;
    private Long distanceKm;

    @Column(unique = true)
    private String idempotencyKey;

    protected Trip(){
    }

    public Trip(
            String tripReference,
            Vehicle vehicle,
            Driver driver,
            Route route,
            LocalDateTime plannedStart,
            String idempotencyKey
    ) {
        this.tripReference = tripReference;
        this.vehicle = vehicle;
        this.driver = driver;
        this.route = route;
        this.plannedStart = plannedStart;
        this.idempotencyKey = idempotencyKey;
        this.status = TripStatus.PLANNED;
    }

    public void start(){
        if(status != TripStatus.PLANNED){
            throw new IllegalStateException("Only planned trips can be started");
        }

        this.status = TripStatus.STARTED;
        this.actualStart = LocalDateTime.now();
        this.startOdometer = vehicle.getOdometerKm();

        vehicle.markOnTrip();
    }

    public void complete(Long endOdometer){
        if(status != TripStatus.STARTED){
            throw new IllegalStateException("Only started trips can be completed");
        }

        if(endOdometer < startOdometer){
            throw new IllegalStateException("End odometer cannot be less than start odometer");
        }

        this.endOdometer = endOdometer;
        this.distanceKm = endOdometer - startOdometer;
        this.actualEnd = LocalDateTime.now();
        this.status = TripStatus.COMPLETED;

        vehicle.updateOdometer(endOdometer);
        vehicle.markAvailable();
    }

    public void cancel(){
        if(status != TripStatus.PLANNED &&  status != TripStatus.STARTED){
            throw new IllegalStateException("Only planned or started trips can be cancelled");
        }

        if(status == TripStatus.STARTED){
            vehicle.markAvailable();
        }

        this.status = TripStatus.CANCELLED;
    }

    public void setTripReference(String tripReference) {
        this.tripReference = tripReference;
    }

    public Long getId() {
        return id;
    }

    public String getTripReference() {
        return tripReference;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Driver getDriver() {
        return driver;
    }

    public Route getRoute() {
        return route;
    }

    public TripStatus getStatus() {
        return status;
    }

    public LocalDateTime getPlannedStart() {
        return plannedStart;
    }

    public LocalDateTime getActualStart() {
        return actualStart;
    }

    public LocalDateTime getActualEnd() {
        return actualEnd;
    }

    public Long getStartOdometer() {
        return startOdometer;
    }

    public Long getEndOdometer() {
        return endOdometer;
    }

    public Long getDistanceKm() {
        return distanceKm;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

}
