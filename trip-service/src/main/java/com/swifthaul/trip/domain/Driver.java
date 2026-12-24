package com.swifthaul.trip.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "drivers")
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Embedded
    @AttributeOverride(
            name = "licenseNo",
            column = @Column(
                    name = "license_no",
                    nullable = false,
                    unique = true
            )
    )
    private LicenseInfo licenseInfo;

    protected Driver() {
    }

    public Driver(String name, LicenseInfo licenseInfo) {
        this.name = name;
        this.licenseInfo = licenseInfo;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LicenseInfo getLicenseInfo() {
        return licenseInfo;
    }
}
