package com.backend.tl1system_fwf_logistics_spring.app.province.repository;

import com.backend.tl1system_fwf_logistics_spring.app.province.model.Province;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProvinceRepository extends CrudRepository<Province, UUID> {

 @Query(
         value = "select * from province " +
                 "where province_id = :provinceId " +
                 "and enable_status = 1 " +
                 "and deleted_status = 0",

         nativeQuery = true
 )
 Province findProvinceByProvinceIdActive(UUID provinceId);
}
