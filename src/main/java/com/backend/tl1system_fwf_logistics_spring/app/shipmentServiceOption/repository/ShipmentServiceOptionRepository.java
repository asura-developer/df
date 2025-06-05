package com.backend.tl1system_fwf_logistics_spring.app.shipmentServiceOption.repository;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentServiceOption.model.ShipmentServiceOption;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShipmentServiceOptionRepository extends CrudRepository<ShipmentServiceOption, UUID> {

   @Query(
           value = "select * from shipment_service_option " +
                   "where shipment_service_id = :shipmentServiceId " +
                   "and (active_at <= now() and (expire_at > now() or expire_at is null)) " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0 ",
           nativeQuery = true
   )
   List<ShipmentServiceOption> findByShipmentServiceId(UUID shipmentServiceId);
}
