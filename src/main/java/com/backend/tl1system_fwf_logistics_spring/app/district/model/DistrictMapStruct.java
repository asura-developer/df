package com.backend.tl1system_fwf_logistics_spring.app.district.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DistrictMapStruct {

     District districtCreateDtoToDistrict(DistrictCreateDto districtCreateDto);

     District districtUpdateDtoToDistrict(DistrictUpdateDto districtUpdateDto);

}
