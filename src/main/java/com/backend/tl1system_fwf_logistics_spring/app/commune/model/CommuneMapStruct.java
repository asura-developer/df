package com.backend.tl1system_fwf_logistics_spring.app.commune.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CommuneMapStruct {

     Commune communeCreateDtoToCommune(CommuneCreateDto communeCreateDto);

     Commune communeUpdateDtoToCommune(CommuneUpdateDto communeUpdateDto);

}
