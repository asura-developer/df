package com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

public record CargoRouteSaveDto(

        UUID cargoRouteId,
        UUID cargoId,
        String mblNumber,
        String hblNumber,
        UUID agentId,
        UUID originCountryId,
        UUID originProvinceId,
        UUID originDistrictId,
        UUID originCommuneId,
        UUID originVillageId,
        UUID destinationCountryId,
        UUID destinationProvinceId,
        UUID destinationDistrictId,
        UUID destinationCommuneId,
        UUID destinationVillageId,
        String carrierName,
        String vesselName,
        String voyageNumber,
        UUID shippingMethodId,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime etdAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime etaAt
) {}
