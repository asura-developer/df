package com.backend.tl1system_fwf_logistics_spring.app.village.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VillageMapStruct {

     Village villageCreateDtoToVillage(VillageCreateDto createDto);

     Village villageUpdateDtoToVillage(VillageUpdateDto updateDto);

}
