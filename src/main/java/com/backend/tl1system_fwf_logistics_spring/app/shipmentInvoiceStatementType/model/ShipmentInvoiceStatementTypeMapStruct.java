package com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatementType.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ShipmentInvoiceStatementTypeMapStruct {

     ShipmentInvoiceStatementType shipmentInvoiceStatementTypeCreateDtoToShipmentInvoiceStatementType(ShipmentInvoiceStatementTypeCreateDto createDto);

     ShipmentInvoiceStatementType shipmentInvoiceStatementTypeUpdateDtoToShipmentInvoiceStatementType(ShipmentInvoiceStatementTypeUpdateDto updateDto);

}
