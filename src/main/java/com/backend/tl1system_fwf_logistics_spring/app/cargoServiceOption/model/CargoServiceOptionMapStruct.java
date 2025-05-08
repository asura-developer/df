package com.backend.tl1system_fwf_logistics_spring.app.cargoServiceOption.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CargoServiceOptionMapStruct {

     CargoServiceOption cargoServiceOptionCreateDtoToCargoServiceOption(CargoServiceOptionCreateDto createDto);

     CargoServiceOption cargoServiceOptionUpdateDtoToCargoServiceOption(CargoServiceOptionUpdateDto updateDto);

}
