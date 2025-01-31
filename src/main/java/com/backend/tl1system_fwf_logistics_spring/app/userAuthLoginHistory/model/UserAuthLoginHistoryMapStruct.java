package com.backend.tl1system_fwf_logistics_spring.app.userAuthLoginHistory.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserAuthLoginHistoryMapStruct {

     UserAuthLoginHistory userAuthLoginHistoryCreateDtoToUserAuthLoginHistory(UserAuthLoginHistoryCreateDto createDto);

     UserAuthLoginHistory userAuthLoginHistoryUpdateDtoToUserAuthLoginHistory(UserAuthLoginHistoryUpdateDto updateDto);

}
