package com.backend.tl1system_fwf_logistics_spring.app.shipmentItem.model;

import java.util.UUID;

public record ShipmentItemSaveDto(
        UUID shipmentItemId,
        UUID commodityId,
        String commodityRemark,
        String hsCode,
        Integer packageAmount,
        Integer pieceAmount,
        Double dimensionLength,
        Double dimensionWidth,
        Double dimensionHeight,
        Double weightValue,
        Double cbmValue

) {}
