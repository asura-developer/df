package com.backend.tl1system_fwf_logistics_spring.app.shipmentServiceOption.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ShipmentServiceOptionMapStruct {

     ShipmentServiceOption shipmentServiceOptionCreateDtoToShipmentServiceOption(ShipmentServiceOptionCreateDto createDto);

     ShipmentServiceOption shipmentServiceOptionUpdateDtoToShipmentServiceOption(ShipmentServiceOptionUpdateDto updateDto);

}
