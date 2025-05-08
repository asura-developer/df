 package com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.model.ShippingMethod;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface ShippingMethodRepository extends CrudRepository<ShippingMethod, UUID> {

 }
