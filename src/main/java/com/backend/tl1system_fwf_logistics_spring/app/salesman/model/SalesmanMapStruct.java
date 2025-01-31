package com.backend.tl1system_fwf_logistics_spring.app.salesman.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SalesmanMapStruct {

     @Mapping(target = "branch.branchId", source = "branchId")
     @Mapping(target = "operationBranch.branchId", source = "operationBranchId")
     @Mapping(target = "salesmanType.salesmanTypeId", source = "salesmanTypeId")
     @Mapping(target = "userAuth.userAuthId", source = "userAuthId")
     Salesman salesmanCreateDtoToSalesman(SalesmanCreateDto salesmanCreateDto);

     @Mapping(target = "branch.branchId", source = "branchId")
     @Mapping(target = "operationBranch.branchId", source = "operationBranchId")
     @Mapping(target = "salesmanType.salesmanTypeId", source = "salesmanTypeId")
     @Mapping(target = "userAuth.userAuthId", source = "userAuthId")
     Salesman salesmanUpdateDtoToSalesman(SalesmanUpdateDto salesmanUpdateDto);

}
