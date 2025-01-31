 package com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatement.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatement.model.ShipmentInvoiceStatement;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface ShipmentInvoiceStatementRepository extends CrudRepository<ShipmentInvoiceStatement, UUID> {

 }
