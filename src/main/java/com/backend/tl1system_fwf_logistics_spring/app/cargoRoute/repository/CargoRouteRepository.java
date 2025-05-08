 package com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model.CargoRoute;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CargoRouteRepository extends CrudRepository<CargoRoute, UUID> {

 }
