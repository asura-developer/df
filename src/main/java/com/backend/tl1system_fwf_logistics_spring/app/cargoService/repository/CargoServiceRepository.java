package com.backend.tl1system_fwf_logistics_spring.app.cargoService.repository;

import com.backend.tl1system_fwf_logistics_spring.app.cargoService.model.CargoService;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface CargoServiceRepository extends CrudRepository<CargoService, UUID> {

    @Query(
           value = "select * from cargo_service " +
                   "where cargo_service_id = :CargoServiceId " +
                   "and deleted_status = 0",
           nativeQuery = true
    )
    CargoService findByCargoServiceId(UUID CargoServiceId);

    @Query(
         value = "select * from cargo_service " +
                 "where cargo_service_id = :CargoServiceId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0 " +
                 "and (active_at <= now() and (expire_at > now() or expire_at is null))" ,
         nativeQuery = true
    )
     CargoService findByCargoServiceIdActive(UUID CargoServiceId);


}
