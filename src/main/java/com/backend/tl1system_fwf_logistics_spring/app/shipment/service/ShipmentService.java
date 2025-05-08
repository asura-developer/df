package com.backend.tl1system_fwf_logistics_spring.app.shipment.service;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainer;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ShipmentService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, Shipment shipment);
     void saveAll(Headers headers, List<Shipment> shipments, List<UUID> deletedShipmentIds);

     Map<String, Object> getDetailByShipmentId(Headers headers, UUID shipmentId);
}
