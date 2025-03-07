 package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model.CompanyCustomerSystemAuthorityPlatform;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CompanyCustomerSystemAuthorityPlatformRepository extends CrudRepository<CompanyCustomerSystemAuthorityPlatform, UUID> {

 }
