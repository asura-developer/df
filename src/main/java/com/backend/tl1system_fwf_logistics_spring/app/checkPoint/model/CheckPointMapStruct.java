package com.backend.tl1system_fwf_logistics_spring.app.checkPoint.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CheckPointMapStruct {

     CheckPoint checkPointCreateDtoToCheckPoint(CheckPointCreateDto checkPointCreateDto);

     CheckPoint checkPointUpdateDtoToCheckPoint(CheckPointUpdateDto checkPointUpdateDto);

}
