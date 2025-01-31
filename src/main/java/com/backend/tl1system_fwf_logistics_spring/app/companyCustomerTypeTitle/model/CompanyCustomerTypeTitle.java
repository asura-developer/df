package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerTypeTitle.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;

import java.util.*;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "company_customer_type_title")
public class CompanyCustomerTypeTitle {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID companyCustomerTypeTitleId;

}