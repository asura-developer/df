package com.backend.tl1system_fwf_logistics_spring.app.salesmanType.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SalesmanTypeMapStruct {

     SalesmanType salesmanTypeCreateDtoToSalesmanType(SalesmanTypeCreateDto salesmanTypeCreateDto);

     SalesmanType salesmanTypeUpdateDtoToSalesmanType(SalesmanTypeUpdateDto salesmanTypeUpdateDto);

}
