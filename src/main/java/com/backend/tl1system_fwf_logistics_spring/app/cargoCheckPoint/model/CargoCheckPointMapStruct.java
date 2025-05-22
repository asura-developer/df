package com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CargoCheckPointMapStruct {

     @Mapping(target = "cargo.cargoId", source = "cargoId")
     @Mapping(target = "site.siteId", source = "siteId")
     @Mapping(target = "checkPoint.checkPointId", source = "checkPointId")
     @Mapping(target = "checkPointBy.userAuthId", source = "checkPointBy")
     CargoCheckPoint cargoCheckPointCreateDtoToCargoCheckPoint(CargoCheckPointCreateDto createDto);

     CargoCheckPoint cargoCheckPointUpdateDtoToCargoCheckPoint(CargoCheckPointUpdateDto updateDto);

}
