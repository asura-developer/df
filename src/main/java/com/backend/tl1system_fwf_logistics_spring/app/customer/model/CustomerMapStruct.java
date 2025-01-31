package com.backend.tl1system_fwf_logistics_spring.app.customer.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerMapStruct {

     @Mapping(target = "companyCustomerPlatform.companyCustomerPlatformId", source = "companyCustomerPlatformId")
     @Mapping(target = "companyCustomerType.companyCustomerTypeId", source = "companyCustomerTypeId")
     @Mapping(target = "branch.branchId", source = "branchId")
     @Mapping(target = "operationBranch.branchId", source = "operationBranchId")
     @Mapping(target = "nationalIdImage.fileManagerId", source = "nationalIdImageId")
     @Mapping(target = "passportImage.fileManagerId", source = "passportImageId")
     @Mapping(target = "country.countryId", source = "countryId")
     @Mapping(target = "province.provinceId", source = "provinceId")
     @Mapping(target = "district.districtId", source = "districtId")
     @Mapping(target = "commune.communeId", source = "communeId")
     @Mapping(target = "salesmanTeam.salesmanTeamId", source = "salesmanTeamId")
     @Mapping(target = "parentCustomer.customerId", source = "parentCustomerId")
     @Mapping(target = "companyPaymentMethod.companyPaymentMethodId", source = "companyPaymentMethodId")
     Customer customerCreateDtoToCustomer(CustomerCreateDto customerCreateDto);

     @Mapping(target = "companyCustomerPlatform.companyCustomerPlatformId", source = "companyCustomerPlatformId")
     @Mapping(target = "companyCustomerType.companyCustomerTypeId", source = "companyCustomerTypeId")
     @Mapping(target = "branch.branchId", source = "branchId")
     @Mapping(target = "operationBranch.branchId", source = "operationBranchId")
     @Mapping(target = "nationalIdImage.fileManagerId", source = "nationalIdImageId")
     @Mapping(target = "passportImage.fileManagerId", source = "passportImageId")
     @Mapping(target = "country.countryId", source = "countryId")
     @Mapping(target = "province.provinceId", source = "provinceId")
     @Mapping(target = "district.districtId", source = "districtId")
     @Mapping(target = "commune.communeId", source = "communeId")
     @Mapping(target = "salesmanTeam.salesmanTeamId", source = "salesmanTeamId")
     @Mapping(target = "parentCustomer.customerId", source = "parentCustomerId")
     @Mapping(target = "companyPaymentMethod.companyPaymentMethodId", source = "companyPaymentMethodId")
     Customer customerUpdateDtoToCustomer(CustomerUpdateDto customerUpdateDto);
}
