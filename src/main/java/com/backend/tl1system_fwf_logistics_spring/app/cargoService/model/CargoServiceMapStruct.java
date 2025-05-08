package com.backend.tl1system_fwf_logistics_spring.app.cargoService.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CargoServiceMapStruct {

     CargoService cargoServiceCreateDtoToCargoService(CargoServiceCreateDto createDto);

     CargoService cargoServiceUpdateDtoToCargoService(CargoServiceUpdateDto updateDto);

}
