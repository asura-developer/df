package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemModule.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CompanyCustomerSystemModuleFilterDto(
                String search,
                List<String> companyCustomerSystemModuleCodes,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
