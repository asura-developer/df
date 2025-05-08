package com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.repository;

import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainer;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CargoContainerRepository extends CrudRepository<CargoContainer, UUID> {

    @Query(
            value = "select * from cargo_container " +
                    "where cargo_container_id = :cargoContainerId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CargoContainer findByCargoContainerId(UUID cargoContainerId);
}
