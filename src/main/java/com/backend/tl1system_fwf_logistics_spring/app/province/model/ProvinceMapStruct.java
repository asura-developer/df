package com.backend.tl1system_fwf_logistics_spring.app.province.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProvinceMapStruct {

     Province provinceCreateDtoToProvince(ProvinceCreateDto provinceCreateDto);

     Province provinceUpdateDtoToProvince(ProvinceUpdateDto provinceUpdateDto);

}
