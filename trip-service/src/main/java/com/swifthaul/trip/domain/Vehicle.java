package com.swifthaul.trip.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true)
    private String registration;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    @Column(nullable = false)
    private Long odometerKm;

    @Version
    private Long version;

    public Vehicle() {
    }

    public Vehicle(String registration,
                   VehicleType type,
                   Long odometerKm) {

        this.registration = registration;
        this.type = type;
        this.odometerKm = odometerKm;
        this.status = VehicleStatus.AVAILABLE;
    }

    public void markOnTrip() {
        this.status = VehicleStatus.ON_TRIP;
    }

    public void markAvailable(){
        if(this.status != VehicleStatus.SERVICE_DUE){
            this.status = VehicleStatus.AVAILABLE;
        }
    }

    public boolean markServiceDue(){
        if(this.status == VehicleStatus.SERVICE_DUE){
            return false;
        }

        this.status = VehicleStatus.SERVICE_DUE;
        return true;
    }

    public void updateOdometer(Long odometerKm) {
        this.odometerKm = odometerKm;
    }

    public Long getId() {
        return id;
    }

    public String getRegistration() {
        return registration;
    }

    public VehicleType getType() {
        return type;
    }

    public void setRegistration(String registration) {
        this.registration = registration;
    }

    public void setType(VehicleType type) {
        this.type = type;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }

    public void setOdometerKm(Long odometerKm) {
        this.odometerKm = odometerKm;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public Long getOdometerKm() {
        return odometerKm;
    }

    public Long getVersion() {
        return version;
    }

}
