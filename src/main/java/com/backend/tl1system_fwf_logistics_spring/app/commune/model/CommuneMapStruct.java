package com.backend.tl1system_fwf_logistics_spring.app.commune.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommuneMapStruct {

     Commune communeCreateDtoToCommune(CommuneCreateDto communeCreateDto);

     Commune communeUpdateDtoToCommune(CommuneUpdateDto communeUpdateDto);

}
