 package com.backend.tl1system_fwf_logistics_spring.app.commodityType.repository;

import com.backend.tl1system_fwf_logistics_spring.app.commodityType.model.CommodityType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CommodityTypeRepository extends CrudRepository<CommodityType, UUID> {

   @Query(
           value = "select * from commodity_type " +
                   "where commodity_type_id = :commodityTypeId " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   CommodityType findByCommodityTypeId(UUID commodityTypeId);
   @Query(
           value = "select * from commodity_type " +
                   "where commodity_type_id = :commodityTypeId " +
                   "and enable_status = 1 " +
                   "and deleted_status = 0",
           nativeQuery = true
   )
   CommodityType findCommodityTypeByCommodityTypeIdActive(UUID commodityTypeId);

}
