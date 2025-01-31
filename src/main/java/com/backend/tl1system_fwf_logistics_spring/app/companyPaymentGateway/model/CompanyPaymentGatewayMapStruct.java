package com.backend.tl1system_fwf_logistics_spring.app.companyPaymentGateway.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CompanyPaymentGatewayMapStruct {

     CompanyPaymentGateway companyPaymentGatewayCreateDtoToCompanyPaymentGateway(CompanyPaymentGatewayCreateDto companyPaymentGatewayCreateDto);

     CompanyPaymentGateway companyPaymentGatewayUpdateDtoToCompanyPaymentGateway(CompanyPaymentGatewayUpdateDto companyPaymentGatewayUpdateDto);

}
