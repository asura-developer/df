package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanyCustomerSystemAuthorityMapStruct {

     CompanyCustomerSystemAuthority companyCustomerSystemAuthorityCreateDtoToCompanyCustomerSystemAuthority(CompanyCustomerSystemAuthorityCreateDto createDto);

     CompanyCustomerSystemAuthority companyCustomerSystemAuthorityUpdateDtoToCompanyCustomerSystemAuthority(CompanyCustomerSystemAuthorityUpdateDto updateDto);

}
