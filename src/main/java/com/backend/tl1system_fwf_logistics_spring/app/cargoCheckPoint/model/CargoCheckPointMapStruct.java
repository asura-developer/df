package com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CargoCheckPointMapStruct {

     CargoCheckPoint cargoCheckPointCreateDtoToCargoCheckPoint(CargoCheckPointCreateDto createDto);

     CargoCheckPoint cargoCheckPointUpdateDtoToCargoCheckPoint(CargoCheckPointUpdateDto updateDto);

}
