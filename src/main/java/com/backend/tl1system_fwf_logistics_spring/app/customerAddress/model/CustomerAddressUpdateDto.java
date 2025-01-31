package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerAddressUpdateDto(
        @NotNull
        UUID customerAddressId,
        Integer primaryStatus,
        UUID countryId,
        UUID provinceId,
        UUID districtId,
        UUID communeId,
        String address
) {

}
