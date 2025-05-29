package com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CargoInvoiceStatementMapStruct {

     CargoInvoiceStatement cargoInvoiceStatementCreateDtoToCargoInvoiceStatement(CargoInvoiceStatementCreateDto createDto);

     CargoInvoiceStatement cargoInvoiceStatementUpdateDtoToCargoInvoiceStatement(CargoInvoiceStatementUpdateDto updateDto);

     @Mapping(target = "invoiceStatementType.invoiceStatementTypeId", source = "invoiceStatementTypeId")
     @Mapping(target = "companyPaymentMethod.companyPaymentMethodId", source = "companyPaymentMethodId")
     CargoInvoiceStatement cargoInvoiceStatementSaveDtoToCargoInvoiceStatement(CargoInvoiceStatementSaveDto updateDto);

}
