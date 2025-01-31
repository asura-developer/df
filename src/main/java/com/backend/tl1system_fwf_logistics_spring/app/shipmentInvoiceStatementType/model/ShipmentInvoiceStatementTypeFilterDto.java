package com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatementType.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ShipmentInvoiceStatementTypeFilterDto(
                String search,
                List<String> shipmentInvoiceStatementTypeCodes,
                String shipmentInvoiceStatementTypeTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
