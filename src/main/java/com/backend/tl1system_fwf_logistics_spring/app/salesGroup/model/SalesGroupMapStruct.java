package com.backend.tl1system_fwf_logistics_spring.app.salesGroup.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SalesGroupMapStruct {

     SalesGroup salesGroupCreateDtoToSalesGroup(SalesGroupCreateDto salesGroupCreateDto);

     SalesGroup salesGroupUpdateDtoToSalesGroup(SalesGroupUpdateDto salesGroupUpdateDto);

}
