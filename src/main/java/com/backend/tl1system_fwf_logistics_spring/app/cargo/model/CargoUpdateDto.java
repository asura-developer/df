package com.backend.tl1system_fwf_logistics_spring.app.cargo.model;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainerSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model.CargoRouteSaveDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CargoUpdateDto(
        @NotNull UUID cargoId,
        String mblNumber,
        String hblNumber,
        String jobNumber,

        @NotNull
        UUID customerId,
        @NotNull
        UUID agentId,

        @NotNull
        UUID cargoServiceId,
        @NotNull
        UUID shippingTermStatusId,
        UUID incotermId,

        @NotBlank
        String shipper,
        @NotNull
        UUID shipperCountryId,
        @NotNull
        UUID shipperProvinceId,
        UUID shipperDistrictId,
        UUID shipperCommuneId,
        UUID shipperVillageId,

        @NotBlank
        String consignee,
        @NotNull
        UUID consigneeCountryId,
        @NotNull
        UUID consigneeProvinceId,
        UUID consigneeDistrictId,
        UUID consigneeCommuneId,
        UUID consigneeVillageId,

        String notifyParty,

        UUID placeOfReceiptCountryId,
        UUID placeOfReceiptProvinceId,
        UUID placeOfReceiptDistrictId,
        UUID placeOfReceiptCommuneId,
        UUID placeOfReceiptVillageId,

        UUID loadingSiteId,
        UUID dischargeSiteId,

        UUID placeOfDeliveryCountryId,
        UUID placeOfDeliveryProvinceId,
        UUID placeOfDeliveryDistrictId,
        UUID placeOfDeliveryCommuneId,
        UUID placeOfDeliveryVillageId,

        String preCarriageBy,

        @NotNull
        UUID uomId,

        UUID freightCurrencyId,
        UUID companyPaymentMethodId,
        UUID chargeableOptionId,
        Integer issuedBillStatus,

        String shippingMark,
        String cargoRemark,
        String description,

        List<CargoContainerSaveDto> cargoContainers,
        List<CargoRouteSaveDto> cargoRoutes
) {}
