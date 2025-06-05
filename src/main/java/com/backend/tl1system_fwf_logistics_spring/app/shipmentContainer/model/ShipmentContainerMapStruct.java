package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentItem.model.ShipmentItemMapStruct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ShipmentItemMapStruct.class})
public interface ShipmentContainerMapStruct {

     ShipmentContainer shipmentContainerCreateDtoToShipmentContainer(ShipmentContainerCreateDto createDto);

     ShipmentContainer shipmentContainerUpdateDtoToShipmentContainer(ShipmentContainerUpdateDto updateDto);

     @Mapping(target = "containerSize.containerSizeId", source = "containerSizeId")
     ShipmentContainer shipmentContainerSaveDtoToShipmentContainer(ShipmentContainerSaveDto saveDto);

}
