package com.backend.tl1system_fwf_logistics_spring.app.shipmentItem.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShipmentItemMapStruct {

     ShipmentItem shipmentCreateDtoToShipment(ShipmentItemCreateDto createDto);

     ShipmentItem shipmentUpdateDtoToShipment(ShipmentItemUpdateDto updateDto);

     @Mapping(target = "commodity.commodityId", source = "commodityId")
     ShipmentItem shipmentSaveDtoToShipment(ShipmentItemSaveDto saveDto);

}
