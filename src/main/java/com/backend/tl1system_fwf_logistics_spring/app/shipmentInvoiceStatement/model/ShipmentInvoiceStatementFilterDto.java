package com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatement.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ShipmentInvoiceStatementFilterDto(
                String search,
                List<UUID> shipmentIds,
                List<String> shipmentInvoiceStatementCodes,
                Integer showAllRecordStatus,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
