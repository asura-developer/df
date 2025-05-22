package com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model;

import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.ShipmentSaveDto;

import java.util.List;
import java.util.UUID;

public record CargoContainerSaveDto(
        UUID cargoContainerId,
        String containerNumber,
        UUID containerSizeId,
        String containerSealNumber,
        List<ShipmentSaveDto> shipments,
        List<UUID> deletedShipmentIds
) {}
