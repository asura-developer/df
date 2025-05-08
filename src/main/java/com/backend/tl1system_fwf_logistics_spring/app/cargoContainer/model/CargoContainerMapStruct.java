package com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model;

import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.ShipmentMapStruct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ShipmentMapStruct.class})
public interface CargoContainerMapStruct {

     CargoContainer cargoContainerCreateDtoToCargoContainer(CargoContainerCreateDto createDto);

     CargoContainer cargoContainerUpdateDtoToCargoContainer(CargoContainerUpdateDto updateDto);

     @Mapping(target = "containerSize.containerSizeId", source = "containerSizeId")
     CargoContainer cargoContainerSaveDtoToCargoContainer(CargoContainerSaveDto saveDto);

}
