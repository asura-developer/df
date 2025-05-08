 package com.backend.tl1system_fwf_logistics_spring.app.cargoServiceOption.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.cargoServiceOption.model.CargoServiceOption;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CargoServiceOptionRepository extends CrudRepository<CargoServiceOption, UUID> {

 }
