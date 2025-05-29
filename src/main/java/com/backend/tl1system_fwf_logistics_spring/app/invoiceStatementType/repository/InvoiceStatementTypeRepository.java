 package com.backend.tl1system_fwf_logistics_spring.app.invoiceStatementType.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.invoiceStatementType.model.InvoiceStatementType;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface InvoiceStatementTypeRepository extends CrudRepository<InvoiceStatementType, UUID> {

 }
