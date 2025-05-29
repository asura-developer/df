package com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.repository;

import com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.model.CargoInvoiceStatement;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CargoInvoiceStatementRepository extends CrudRepository<CargoInvoiceStatement, UUID> {

}
