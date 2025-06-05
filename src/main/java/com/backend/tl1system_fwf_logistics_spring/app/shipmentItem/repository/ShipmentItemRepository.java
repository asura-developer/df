package com.backend.tl1system_fwf_logistics_spring.app.shipmentItem.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentItem.model.ShipmentItem;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ShipmentItemRepository extends CrudRepository<ShipmentItem, UUID> {

   @Query(
           value = "select * from shipment_item " +
                   "where shipment_container_id = :shipmentContainerId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   List<ShipmentItem> findByShipmentContainerId(UUID shipmentContainerId);

   @Query(
           value = "select * from shipment_item " +
                   "where shipment_item_id = :shipmentItemId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   ShipmentItem findByShipmentItemId(UUID shipmentItemId);

   @Modifying
   @Query(
           value = "update shipment_item " +
                   "set deleted_by = :deletedBy, " +
                   "deleted_at = :deletedAt, " +
                   "operation_status = 0, " +
                   "visible_status = 0, " +
                   "enable_status = 0, " +
                   "deleted_status = 1 " +
                   "where shipment_item_id in :shipmentItemIds " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Integer deleteByShipmentItemIds(List<UUID> shipmentItemIds, UUID deletedBy, LocalDateTime deletedAt);
}
