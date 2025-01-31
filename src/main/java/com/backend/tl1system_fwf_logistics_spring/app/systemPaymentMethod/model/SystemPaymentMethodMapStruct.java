package com.backend.tl1system_fwf_logistics_spring.app.systemPaymentMethod.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SystemPaymentMethodMapStruct {

     SystemPaymentMethod systemPaymentMethodCreateDtoToSystemPaymentMethod(SystemPaymentMethodCreateDto systemPaymentMethodCreateDto);

     SystemPaymentMethod systemPaymentMethodUpdateDtoToSystemPaymentMethod(SystemPaymentMethodUpdateDto systemPaymentMethodUpdateDto);

}
