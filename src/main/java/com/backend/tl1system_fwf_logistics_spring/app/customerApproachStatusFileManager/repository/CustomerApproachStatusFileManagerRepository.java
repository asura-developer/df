package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.repository;

import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model.CustomerApproachStatusFileManager;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CustomerApproachStatusFileManagerRepository extends CrudRepository<CustomerApproachStatusFileManager, UUID> {
    @Query(
            value = "select * from customer_approach_status_file_manager " +
                    "where customer_approach_status_file_manager_id = :customerApproachStatusFileManagerId " +
                    "and enable_status = 1 " +
                    "and deleted_status = 0",
            nativeQuery = true
    )
    CustomerApproachStatusFileManager findByCustomerApproachStatusFileManagerId(UUID customerApproachStatusFileManagerId);
}
