package com.backend.tl1system_fwf_logistics_spring.app.shipment.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface ShipmentRepository extends CrudRepository<Shipment, UUID> {

   @Query(
           value = "select * from shipment " +
                   "where shipment_id = :shipmentId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Shipment findByShipmentId(UUID shipmentId);
}
