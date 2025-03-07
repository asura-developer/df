 package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.repository;

 import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.model.CompanyCustomerSystemAuthority;
 import org.springframework.data.repository.CrudRepository;
 import org.springframework.stereotype.Repository;
 import java.util.UUID;

 @Repository
 public interface CompanyCustomerSystemAuthorityRepository extends CrudRepository<CompanyCustomerSystemAuthority, UUID> {

 }
