package com.backend.tl1system_fwf_logistics_spring.app.commune.repository;

import com.backend.tl1system_fwf_logistics_spring.app.commune.model.Commune;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CommuneRepository extends CrudRepository<Commune, UUID> {
 @Query(
         value = "select * from commune " +
                 "where commune_id = :communeId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0",
         nativeQuery = true
 )
 Commune findByCommuneIdActive(UUID communeId);

 @Query(
         value = "select count(commune_id) from commune " +
                 "where district_id = :districtId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0",

         nativeQuery = true
 )
 Integer countByDistrictId(UUID districtId);
}
