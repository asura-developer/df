package com.backend.tl1system_fwf_logistics_spring.app.currency.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CurrencyMapStruct {

     Currency currencyCreateDtoToCurrency(CurrencyCreateDto createDto);

     Currency currencyUpdateDtoToCurrency(CurrencyUpdateDto updateDto);

}
