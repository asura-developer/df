package com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.service;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainer;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model.CargoRoute;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CargoRouteService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, CargoRoute cargoRoute);
     void saveAll(Headers headers, List<CargoRoute> cargoRoutes, List<UUID> deletedCargoRouteIds);

     Map<String, Object> getDetailByCargoRouteId(Headers headers, UUID cargoRouteId);
}
