package com.backend.tl1system_fwf_logistics_spring.app.cargoService.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CargoServiceFilterDto(
                String search,
                Integer showOptionStatus,
                List<String> cargoServiceCodes,
                String cargoServiceTitle,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
