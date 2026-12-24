package com.swifthaul.trip.domain;

import jakarta.persistence.Embeddable;

import java.time.LocalDate;

@Embeddable
public class LicenseInfo {

    private  String licenseNo;

    private String licenseClass;

    private LocalDate expiryDate;

    protected LicenseInfo() {
    }

    public LicenseInfo(String licenseNo,
                       String licenseClass,
                       LocalDate expiryDate) {

        this.licenseNo = licenseNo;
        this.licenseClass = licenseClass;
        this.expiryDate = expiryDate;
    }

    public boolean isValidOn(LocalDate date) {
        return !expiryDate.isBefore(date);
    }

    public String getLicenseNo() {
        return licenseNo;
    }

    public String getLicenseClass() {
        return licenseClass;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public String maskedLicenseNo(){
        if(licenseNo==null || licenseNo.isBlank()){
            return "****";
        }

        int visibleCharacters = Math.min(4,licenseNo.length());
        int maskedCharacters = licenseNo.length() - visibleCharacters;

        return "*".repeat(maskedCharacters) + licenseNo.substring(maskedCharacters);
    }
}
