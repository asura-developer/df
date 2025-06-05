package com.backend.tl1system_fwf_logistics_spring.app.shipmentInvoiceStatement.model;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.app.company.model.Company;
import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.model.CompanyPaymentMethod;
import com.backend.tl1system_fwf_logistics_spring.app.currency.model.Currency;
import com.backend.tl1system_fwf_logistics_spring.app.invoiceStatementType.model.InvoiceStatementType;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.util.*;
import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "shipment_invoice_statement")
public class ShipmentInvoiceStatement {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID shipmentInvoiceStatementId;

    private String shipmentInvoiceStatementCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    private Shipment shipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_statement_type_id")
    private InvoiceStatementType invoiceStatementType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_payment_method_id")
    private CompanyPaymentMethod companyPaymentMethod;

    private String invoiceStatementTitle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id")
    private Currency currency;

    private Double amount;
    private Double amountUsd;
    private Integer quantity;
    private Double taxRate;
    private Double taxAmount;
    private Double taxAmountUsd;
    private Double totalAmount;
    private Double totalAmountUsd;
    private Double rateExchange;
    private String statementRemark;

    private LocalDateTime activeAt;
    private LocalDateTime expireAt;
    private Integer operationStatus;
    private Integer visibleStatus;
    private Integer enableStatus;
    private Integer deletedStatus;
    private String deletedRemark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deleted_by")
    private UserAuth deletedBy;

    private LocalDateTime deletedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private UserAuth createdBy;

    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private UserAuth updatedBy;

    private LocalDateTime updatedAt;
    private String groupReferenceNumber;
    @CreationTimestamp
    private LocalDateTime rowCreatedAt;

}