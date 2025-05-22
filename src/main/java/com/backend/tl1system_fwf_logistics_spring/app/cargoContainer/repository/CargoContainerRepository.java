package com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.repository;

import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainer;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface CargoContainerRepository extends CrudRepository<CargoContainer, UUID> {

    @Query(
            value = "select * from cargo_container " +
                    "where cargo_id = :cargoId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    List<CargoContainer> findByCargoId(UUID cargoId);

    @Query(
            value = "select * from cargo_container " +
                    "where cargo_container_id = :cargoContainerId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CargoContainer findByCargoContainerId(UUID cargoContainerId);

    @Query(
            value = "select * from cargo_container " +
                    "where container_number = :containerNumber " ,
            nativeQuery = true
    )
    CargoContainer findByContainerNumber(String containerNumber);

    @Query(
            value = "select * from cargo_container " +
                    "where container_number = :containerNumber " +
                    "and cargo_container_id != :excludeCargoContainerId" ,
            nativeQuery = true
    )
    CargoContainer findByContainerNumber(String containerNumber, UUID excludeCargoContainerId);



    @Query(
            value = "select * from cargo_container " +
                    "where container_seal_number = :containerSealNumber " ,
            nativeQuery = true
    )
    CargoContainer findByContainerSealNumber(String containerSealNumber);

    @Query(
            value = "select * from cargo_container " +
                    "where container_seal_number = :containerSealNumber " +
                    "and cargo_container_id != :excludeCargoContainerId" ,
            nativeQuery = true
    )
    CargoContainer findByContainerSealNumber(String containerSealNumber, UUID excludeCargoContainerId);

    @Modifying
    @Query(
            value = "update cargo_container " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where cargo_container_id in :cargoContainerIds " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    Integer deleteByCargoContainerIds(List<UUID> cargoContainerIds, UUID deletedBy, LocalDateTime deletedAt);

}
