package com.backend.tl1system_fwf_logistics_spring.app.shipmentService.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentService.model.ShipmentService;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ShipmentServiceRepository extends CrudRepository<ShipmentService, UUID> {

    @Query(
           value = "select * from shipment_service " +
                   "where shipment_service_id = :shipmentServiceId " +
                   "and deleted_status = 0",
           nativeQuery = true
    )
    ShipmentService findByShipmentServiceId(UUID shipmentServiceId);

    @Query(
         value = "select * from shipment_service " +
                 "where shipment_service_id = :shipmentServiceId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0 " +
                 "and (active_at <= now() and (expire_at > now() or expire_at is null))" ,
         nativeQuery = true
    )
    ShipmentService findByShipmentServiceIdActive(UUID shipmentServiceId);


}
