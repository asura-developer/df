package com.backend.tl1system_fwf_logistics_spring.app.shipmentItem.service;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentItem.model.ShipmentItem;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ShipmentItemService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, ShipmentItem shipmentItem);
     void saveAll(Headers headers, List<ShipmentItem> shipmentItems, List<UUID> deletedShipmentItemIds);

     Map<String, Object> getDetailByShipmentItemId(Headers headers, UUID shipmentItemId);
}
