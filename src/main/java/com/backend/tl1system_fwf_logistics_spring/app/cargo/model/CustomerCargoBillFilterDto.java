package com.backend.tl1system_fwf_logistics_spring.app.cargo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerCargoBillFilterDto(
        UUID cargoId,
        List<UUID> cargoRouteIds
) {}
