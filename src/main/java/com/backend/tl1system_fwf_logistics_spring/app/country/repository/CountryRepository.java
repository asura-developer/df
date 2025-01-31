package com.backend.tl1system_fwf_logistics_spring.app.country.repository;

import com.backend.tl1system_fwf_logistics_spring.app.country.model.Country;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CountryRepository extends CrudRepository<Country, UUID> {

 @Query(
         value = "select * from country " +
                 "where country_id = :countryId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0",
         nativeQuery = true
 )
 Country findCountryByCountryIdActive(UUID countryId);
}
