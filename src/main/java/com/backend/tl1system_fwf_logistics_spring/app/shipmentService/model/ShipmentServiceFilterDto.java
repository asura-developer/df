package com.backend.tl1system_fwf_logistics_spring.app.shipmentService.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record ShipmentServiceFilterDto(
                String search,
                Integer showOptionStatus,
                List<String> shipmentServiceCodes,
                String shipmentServiceTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
