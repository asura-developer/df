package com.backend.tl1system_fwf_logistics_spring.app.shipment.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShipmentMapStruct {

     Shipment shipmentCreateDtoToShipment(ShipmentCreateDto createDto);

     Shipment shipmentUpdateDtoToShipment(ShipmentUpdateDto updateDto);

     @Mapping(target = "commodity.commodityId", source = "commodityId")
     Shipment shipmentSaveDtoToShipment(ShipmentSaveDto saveDto);

}
