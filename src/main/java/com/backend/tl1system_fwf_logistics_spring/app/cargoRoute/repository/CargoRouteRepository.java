 package com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model.CargoRoute;
 import org.springframework.data.jpa.repository.Modifying;
 import org.springframework.data.jpa.repository.Query;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;

 import java.time.LocalDateTime;
 import java.util.List;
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

    @Modifying
    @Query(
            value = "update cargo_route " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where cargo_route_id in :cargoRouteIds " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByCargoRouteIds(List<UUID> cargoRouteIds, UUID deletedBy, LocalDateTime deletedAt);

    @Query(
            value = "select * from cargo_route " +
                    "where hbl_number = :hblNumber " ,
            nativeQuery = true
    )
    CargoRoute findByHBLNumber(String hblNumber);

    @Query(
            value = "select * from cargo_route " +
                    "where hbl_number = :hblNumber " +
                    "and cargo_route_id != :excludeCargoRouteId" ,
            nativeQuery = true
    )
    CargoRoute findByHBLNumber(String hblNumber, UUID excludeCargoRouteId);
}
