 package com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model.CargoRoute;
 import org.springframework.data.jpa.repository.Query;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

@Repository
public interface CargoRouteRepository extends CrudRepository<CargoRoute, UUID> {

   @Query(
           value = "select * from cargo_route " +
                   "where cargo_route_id = :cargoRouteId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   CargoRoute findByCargoRouteId(UUID cargoRouteId);
}
