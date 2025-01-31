 package com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatementType.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatementType.model.ShipmentInvoiceStatementType;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface ShipmentInvoiceStatementTypeRepository extends CrudRepository<ShipmentInvoiceStatementType, UUID> {

 }
