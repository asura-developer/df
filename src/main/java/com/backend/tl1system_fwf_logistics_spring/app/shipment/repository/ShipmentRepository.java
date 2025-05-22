package com.backend.tl1system_fwf_logistics_spring.app.shipment.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ShipmentRepository extends CrudRepository<Shipment, UUID> {

   @Query(
           value = "select * from shipment " +
                   "where cargo_container_id = :cargoContainerId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   List<Shipment> findByCargoContainerId(UUID cargoContainerId);

   @Query(
           value = "select * from shipment " +
                   "where shipment_id = :shipmentId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Shipment findByShipmentId(UUID shipmentId);

   @Modifying
   @Query(
           value = "update shipment " +
                   "set deleted_by = :deletedBy, " +
                   "deleted_at = :deletedAt, " +
                   "operation_status = 0, " +
                   "visible_status = 0, " +
                   "enable_status = 0, " +
                   "deleted_status = 1 " +
                   "where shipment_id in :shipmentIds " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Integer deleteByShipmentIds(List<UUID> shipmentIds, UUID deletedBy, LocalDateTime deletedAt);
}
