package com.backend.tl1system_fwf_logistics_spring.app.cargo.repository;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import com.backend.tl1system_fwf_logistics_spring.app.cargo.model.Cargo;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CargoRepository extends CrudRepository<Cargo, UUID> {

   @Query(
           value = "select * from cargo " +
                   "where cargo_id = :cargoId " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Cargo findByCargoId(UUID cargoId);

   @Query(
           value = "select * from cargo " +
                   "where cargo_id = :cargoId " +
                   "and issued_bill_status = 1 " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Cargo findCargoIssuedByCargoId(UUID cargoId);
}
