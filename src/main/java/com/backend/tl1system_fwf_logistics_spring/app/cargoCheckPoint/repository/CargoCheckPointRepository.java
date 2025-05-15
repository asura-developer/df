 package com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.model.CargoCheckPoint;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CargoCheckPointRepository extends CrudRepository<CargoCheckPoint, UUID> {

 }
