package com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.repository;

import com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.model.CargoCheckPoint;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CargoCheckPointRepository extends CrudRepository<CargoCheckPoint, UUID> {
   @Query(
           value = "select * from cargo_check_point " +
                   "where cargo_check_point_id = :cargoCheckPointId " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   CargoCheckPoint findByCargoCheckPointId(UUID cargoCheckPointId);

   @Query(
           value = "select * from cargo_check_point " +
                   "where cargo_id = :cargoId " +
                   "and check_point_id = :checkPointId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   List<CargoCheckPoint> findCheckPoint(UUID cargoId, UUID checkPointId);
   @Query(
           value = "select * from cargo_check_point " +
                   "where cargo_id = :cargoId " +
                   "and check_point_id in :checkPointIds " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   List<CargoCheckPoint> findCheckPoint(UUID cargoId, List<UUID> checkPointIds);
}
