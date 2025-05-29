package com.backend.tl1system_fwf_logistics_spring.app.invoiceStatementType.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record InvoiceStatementTypeFilterDto(
                String search,
                List<UUID> excludeInvoiceStatementTypeIds,
                List<String> invoiceStatementTypeCodes,
                String invoiceStatementTypeTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
