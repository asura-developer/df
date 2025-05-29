package com.backend.tl1system_fwf_logistics_spring.app.cargo.model;

import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainerMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.model.CargoInvoiceStatementMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model.CargoRouteMapStruct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {
        CargoContainerMapStruct.class,
        CargoRouteMapStruct.class,
        CargoInvoiceStatementMapStruct.class
})
public interface CargoMapStruct {

     @Mapping(target = "customer.customerId", source = "customerId")
     @Mapping(target = "cargoService.cargoServiceId", source = "cargoServiceId")
     @Mapping(target = "shippingTermStatus.shippingTermStatusId", source = "shippingTermStatusId")
     @Mapping(target = "incoterm.incotermId", source = "incotermId")
     @Mapping(target = "shipperCountry.countryId", source = "shipperCountryId")
     @Mapping(target = "shipperProvince.provinceId", source = "shipperProvinceId")
     @Mapping(target = "shipperDistrict.districtId", source = "shipperDistrictId")
     @Mapping(target = "shipperCommune.communeId", source = "shipperCommuneId")
     @Mapping(target = "shipperVillage.villageId", source = "shipperVillageId")
     @Mapping(target = "consigneeCountry.countryId", source = "consigneeCountryId")
     @Mapping(target = "consigneeProvince.provinceId", source = "consigneeProvinceId")
     @Mapping(target = "consigneeDistrict.districtId", source = "consigneeDistrictId")
     @Mapping(target = "consigneeCommune.communeId", source = "consigneeCommuneId")
     @Mapping(target = "consigneeVillage.villageId", source = "consigneeVillageId")
     @Mapping(target = "placeOfReceiptCountry.countryId", source = "placeOfReceiptCountryId")
     @Mapping(target = "placeOfReceiptProvince.provinceId", source = "placeOfReceiptProvinceId")
     @Mapping(target = "placeOfReceiptDistrict.districtId", source = "placeOfReceiptDistrictId")
     @Mapping(target = "placeOfReceiptCommune.communeId", source = "placeOfReceiptCommuneId")
     @Mapping(target = "placeOfReceiptVillage.villageId", source = "placeOfReceiptVillageId")
     @Mapping(target = "loadingSite.siteId", source = "loadingSiteId")
     @Mapping(target = "dischargeSite.siteId", source = "dischargeSiteId")
     @Mapping(target = "placeOfDeliveryCountry.countryId", source = "placeOfDeliveryCountryId")
     @Mapping(target = "placeOfDeliveryProvince.provinceId", source = "placeOfDeliveryProvinceId")
     @Mapping(target = "placeOfDeliveryDistrict.districtId", source = "placeOfDeliveryDistrictId")
     @Mapping(target = "placeOfDeliveryCommune.communeId", source = "placeOfDeliveryCommuneId")
     @Mapping(target = "placeOfDeliveryVillage.villageId", source = "placeOfDeliveryVillageId")
     @Mapping(target = "uom.uomId", source = "uomId")
     @Mapping(target = "freightCurrency.currencyId", source = "freightCurrencyId")
     @Mapping(target = "companyPaymentMethod.companyPaymentMethodId", source = "companyPaymentMethodId")
     @Mapping(target = "chargeableOption.chargeableOptionId", source = "chargeableOptionId")
     Cargo cargoCreateDtoToCargo(CargoCreateDto createDto);

     @Mapping(target = "customer.customerId", source = "customerId")
     @Mapping(target = "cargoService.cargoServiceId", source = "cargoServiceId")
     @Mapping(target = "shippingTermStatus.shippingTermStatusId", source = "shippingTermStatusId")
     @Mapping(target = "incoterm.incotermId", source = "incotermId")
     @Mapping(target = "shipperCountry.countryId", source = "shipperCountryId")
     @Mapping(target = "shipperProvince.provinceId", source = "shipperProvinceId")
     @Mapping(target = "shipperDistrict.districtId", source = "shipperDistrictId")
     @Mapping(target = "shipperCommune.communeId", source = "shipperCommuneId")
     @Mapping(target = "shipperVillage.villageId", source = "shipperVillageId")
     @Mapping(target = "consigneeCountry.countryId", source = "consigneeCountryId")
     @Mapping(target = "consigneeProvince.provinceId", source = "consigneeProvinceId")
     @Mapping(target = "consigneeDistrict.districtId", source = "consigneeDistrictId")
     @Mapping(target = "consigneeCommune.communeId", source = "consigneeCommuneId")
     @Mapping(target = "consigneeVillage.villageId", source = "consigneeVillageId")
     @Mapping(target = "placeOfReceiptCountry.countryId", source = "placeOfReceiptCountryId")
     @Mapping(target = "placeOfReceiptProvince.provinceId", source = "placeOfReceiptProvinceId")
     @Mapping(target = "placeOfReceiptDistrict.districtId", source = "placeOfReceiptDistrictId")
     @Mapping(target = "placeOfReceiptCommune.communeId", source = "placeOfReceiptCommuneId")
     @Mapping(target = "placeOfReceiptVillage.villageId", source = "placeOfReceiptVillageId")
     @Mapping(target = "loadingSite.siteId", source = "loadingSiteId")
     @Mapping(target = "dischargeSite.siteId", source = "dischargeSiteId")
     @Mapping(target = "placeOfDeliveryCountry.countryId", source = "placeOfDeliveryCountryId")
     @Mapping(target = "placeOfDeliveryProvince.provinceId", source = "placeOfDeliveryProvinceId")
     @Mapping(target = "placeOfDeliveryDistrict.districtId", source = "placeOfDeliveryDistrictId")
     @Mapping(target = "placeOfDeliveryCommune.communeId", source = "placeOfDeliveryCommuneId")
     @Mapping(target = "placeOfDeliveryVillage.villageId", source = "placeOfDeliveryVillageId")
     @Mapping(target = "uom.uomId", source = "uomId")
     @Mapping(target = "freightCurrency.currencyId", source = "freightCurrencyId")
     @Mapping(target = "companyPaymentMethod.companyPaymentMethodId", source = "companyPaymentMethodId")
     @Mapping(target = "chargeableOption.chargeableOptionId", source = "chargeableOptionId")
     Cargo cargoUpdateDtoToCargo(CargoUpdateDto updateDto);

     Cargo cargoInvoiceStatementCreateDtoToCargo(CargoInvoiceStatementCreateDto createDto);

}
