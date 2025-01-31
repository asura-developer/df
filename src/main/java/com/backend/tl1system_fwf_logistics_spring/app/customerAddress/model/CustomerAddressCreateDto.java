package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerAddressCreateDto(
        UUID customerAddressId,
        Integer primaryStatus,
        UUID countryId,
        UUID provinceId,
        UUID districtId,
        UUID communeId,
        String address
) {

}
