package com.backend.tl1system_fwf_logistics_spring.app.shipment.model;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatement.model.ShipmentInvoiceStatementSaveDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShipmentInvoiceStatementCreateDto(
        UUID shipmentId,
        List<ShipmentInvoiceStatementSaveDto> shipmentInvoiceStatements
) {}
