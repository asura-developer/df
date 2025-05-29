package com.backend.tl1system_fwf_logistics_spring.app.invoiceStatementType.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InvoiceStatementTypeMapStruct {

     InvoiceStatementType invoiceStatementTypeCreateDtoToInvoiceStatementType(InvoiceStatementTypeCreateDto createDto);

     InvoiceStatementType invoiceStatementTypeUpdateDtoToInvoiceStatementType(InvoiceStatementTypeUpdateDto updateDto);

}
