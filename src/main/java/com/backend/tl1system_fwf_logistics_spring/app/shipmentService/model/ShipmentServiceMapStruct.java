package com.backend.tl1system_fwf_logistics_spring.app.shipmentService.model;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ShipmentServiceMapStruct {

     ShipmentService shipmentServiceCreateDtoToShipmentService(ShipmentServiceCreateDto createDto);

     ShipmentService shipmentServiceUpdateDtoToShipmentService(ShipmentServiceUpdateDto updateDto);

}
