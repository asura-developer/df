package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.repository;

import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.CustomerAddress;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface CustomerAddressRepository extends CrudRepository<CustomerAddress, UUID> {

    @Query(
            value = "select * from customer_address " +
                    "where customer_address_id = :customerAddressId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CustomerAddress findCustomerAddressByCustomerAddressId(UUID customerAddressId);

    @Query(
            value = "select * from customer_address " +
                    "where customer_id = :customerId " +
                    "and customer_address_id = :customerAddressId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0 " +
                    "limit 1 ",
            nativeQuery = true
    )
    CustomerAddress findCustomerAddressByExistInCustomer(UUID customerAddressId, UUID customerId);

    @Modifying
    @Query(
            value = "update customer_address " +
                    "set deleted_by = :deletedBy, " +
                    "deleted_at = :deletedAt, " +
                    "operation_status = 0, " +
                    "visible_status = 0, " +
                    "enable_status = 0, " +
                    "deleted_status = 1 " +
                    "where customer_address_id in :deletedCustomerAddressIds " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    void deleteByCustomerAddressIds(List<UUID> deletedCustomerAddressIds, UUID deletedBy, LocalDateTime deletedAt);

    @Query(
            value = "select * from customer_address " +
                    "where customer_address_id = :customerAddressId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CustomerAddress findByCustomerAddressId(UUID customerAddressId);
}
