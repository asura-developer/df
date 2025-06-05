package com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatement.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShipmentInvoiceStatementSaveDto(
        UUID invoiceStatementTypeId,
        String invoiceStatementTitle,
        UUID companyPaymentMethodId,
        Double taxRate,
        Integer quantity,
        Double amount
) {}
