package com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatementType.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;

import java.util.*;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "shipment_invoice_statement_type")
public class ShipmentInvoiceStatementType {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID shipmentInvoiceStatementTypeId;

}