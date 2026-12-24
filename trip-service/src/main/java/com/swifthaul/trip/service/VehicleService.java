package com.swifthaul.trip.service;

import com.swifthaul.trip.domain.VehicleStatus;
import com.swifthaul.trip.domain.VehicleType;
import com.swifthaul.trip.repository.VehicleRepository;
import com.swifthaul.trip.web.dto.VehicleResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly=true)
public class VehicleService {

    private final VehicleRepository  vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public Page<VehicleResponse> searchVehicles(
            VehicleType type,
            VehicleStatus status,
            Pageable pageable
    ){
        return vehicleRepository
                .searchVehicles(type, status, pageable)
                .map(VehicleResponse::from);
    }
}
