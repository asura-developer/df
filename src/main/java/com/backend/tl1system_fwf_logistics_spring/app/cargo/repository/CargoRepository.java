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
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Cargo findByCargoIdActive(UUID cargoId);

   @Query(
           value = "select * from cargo " +
                   "where cargo_id = :cargoId " +
                   "and issued_bill_status = 1 " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   Cargo findCargoIssuedByCargoId(UUID cargoId);

   @Query(
           value = "select * from cargo " +
                   "where mbl_number = :mblNumber ",
           nativeQuery = true
   )
   Cargo findByMblNumber(String mblNumber);
   @Query(
           value = "select * from cargo " +
                   "where mbl_number = :mblNumber " +
                   "and cargo_id != :excludeCargoId ",
           nativeQuery = true
   )
   Cargo findByMblNumber(String mblNumber, UUID excludeCargoId);


   @Query(
           value = "select * from cargo " +
                   "where hbl_number = :hblNumber ",
           nativeQuery = true
   )
   Cargo findByHblNumber(String hblNumber);

   @Query(
           value = "select * from cargo " +
                   "where hbl_number = :hblNumber " +
                   "and cargo_id != :excludeCargoId ",
           nativeQuery = true
   )
   Cargo findByHblNumber(String hblNumber, UUID excludeCargoId);

   @Query(
           value = "select * from cargo " +
                   "where job_number = :jobNumber ",
           nativeQuery = true
   )
   Cargo findByJobNumber(String jobNumber);

   @Query(
           value = "select * from cargo " +
                   "where job_number = :jobNumber " +
                   "and cargo_id != :excludeCargoId ",
           nativeQuery = true
   )
   Cargo findByJobNumber(String jobNumber, UUID excludeCargoId);

   @Query(
           value = "select * from cargo " +
                   "where bl_code = :blCode ",
           nativeQuery = true
   )
   Cargo findByBLCode(String blCode);

   @Query(
           value = "select * from cargo " +
                   "where bl_code = :blCode " +
                   "and cargo_id != :excludeCargoId ",
           nativeQuery = true
   )
   Cargo findByBLCode(String blCode, UUID excludeCargoId);
}
