package com.swifthaul.trip.web.dto;

import com.swifthaul.trip.domain.Driver;

public record DriverResponse(
        Long id,
        String name,
        String licenseNo
) {
    public static DriverResponse from(Driver driver) {
        return new DriverResponse(
                driver.getId(),
                driver.getName(),
                driver.getLicenseInfo().maskedLicenseNo()
        );
    }
}
