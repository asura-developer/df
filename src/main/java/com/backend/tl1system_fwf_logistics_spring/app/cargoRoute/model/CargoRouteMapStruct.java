package com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CargoRouteMapStruct {

     CargoRoute cargoRouteCreateDtoToCargoRoute(CargoRouteCreateDto createDto);

     CargoRoute cargoRouteUpdateDtoToCargoRoute(CargoRouteUpdateDto updateDto);

     @Mapping(target = "cargo.cargoId", source = "cargoId")
     @Mapping(target = "agent.agentId", source = "agentId")
     @Mapping(target = "shippingMethod.shippingMethodId", source = "shippingMethodId")
     @Mapping(target = "originCountry.countryId", source = "originCountryId")
     @Mapping(target = "originProvince.provinceId", source = "originProvinceId")
     @Mapping(target = "originDistrict.districtId", source = "originDistrictId")
     @Mapping(target = "originCommune.communeId", source = "originCommuneId")
     @Mapping(target = "originVillage.villageId", source = "originVillageId")
     @Mapping(target = "destinationCountry.countryId", source = "destinationCountryId")
     @Mapping(target = "destinationProvince.provinceId", source = "destinationProvinceId")
     @Mapping(target = "destinationDistrict.districtId", source = "destinationDistrictId")
     @Mapping(target = "destinationCommune.communeId", source = "destinationCommuneId")
     @Mapping(target = "destinationVillage.villageId", source = "destinationVillageId")
     CargoRoute cargoRouteSaveDtoToCargoRoute(CargoRouteSaveDto saveDto);

}
