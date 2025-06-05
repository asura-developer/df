package com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatement.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShipmentInvoiceStatementMapStruct {

     ShipmentInvoiceStatement shipmentInvoiceStatementCreateDtoToShipmentInvoiceStatement(ShipmentInvoiceStatementCreateDto createDto);

     ShipmentInvoiceStatement shipmentInvoiceStatementUpdateDtoToShipmentInvoiceStatement(ShipmentInvoiceStatementUpdateDto updateDto);

     @Mapping(target = "invoiceStatementType.invoiceStatementTypeId", source = "invoiceStatementTypeId")
     @Mapping(target = "companyPaymentMethod.companyPaymentMethodId", source = "companyPaymentMethodId")
     ShipmentInvoiceStatement shipmentInvoiceStatementSaveDtoToShipmentInvoiceStatement(ShipmentInvoiceStatementSaveDto updateDto);

}
