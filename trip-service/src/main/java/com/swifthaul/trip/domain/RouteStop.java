package com.swifthaul.trip.domain;

import jakarta.persistence.*;

@Entity
@Table(
        name = "route_stops",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"route_id","stop_order"}
                )
        }
)
public class RouteStop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String place;

    @Column(name = "stop_order", nullable = false)
    private Integer stopOrder;

    @Column(name = "distance_from_previous_km", nullable = false)
    private Integer distanceFromPreviousKm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id",nullable = false)
    private Route route;

    protected RouteStop() {
    }

    public RouteStop(
            String place,
            Integer stopOrder,
            Integer distanceFromPreviousKm
    ) {
        this.place = place;
        this.stopOrder = stopOrder;
        this.distanceFromPreviousKm = distanceFromPreviousKm;
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    public Long getId() {
        return id;
    }

    public String getPlace() {
        return place;
    }

    public Integer getStopOrder() {
        return stopOrder;
    }

    public Integer getDistanceFromPreviousKm() {
        return distanceFromPreviousKm;
    }

    public Route getRoute() {
        return route;
    }

}
