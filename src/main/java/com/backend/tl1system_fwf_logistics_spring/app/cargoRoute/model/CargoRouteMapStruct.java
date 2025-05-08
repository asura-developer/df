package com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CargoRouteMapStruct {

     CargoRoute cargoRouteCreateDtoToCargoRoute(CargoRouteCreateDto createDto);

     CargoRoute cargoRouteUpdateDtoToCargoRoute(CargoRouteUpdateDto updateDto);

}
