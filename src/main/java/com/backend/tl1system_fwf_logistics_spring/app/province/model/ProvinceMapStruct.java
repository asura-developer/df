package com.backend.tl1system_fwf_logistics_spring.app.province.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProvinceMapStruct {

     Province provinceCreateDtoToProvince(ProvinceCreateDto provinceCreateDto);

     Province provinceUpdateDtoToProvince(ProvinceUpdateDto provinceUpdateDto);

}
