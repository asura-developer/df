package com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.service;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainer;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CargoContainerService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, CargoContainer cargoContainer);
     void saveAll(Headers headers, List<CargoContainer> cargoContainers, List<UUID> deletedCargoContainerIds);

     Map<String, Object> getDetailByCargoContainerId(Headers headers, UUID cargoContainerId);
}
