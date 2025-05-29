package com.backend.tl1system_fwf_logistics_spring.app.cargo.model;

import com.backend.tl1system_fwf_logistics_spring.app.agent.model.Agent;
import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.model.CargoCheckPoint;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainer;
import com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.model.CargoInvoiceStatement;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model.CargoRoute;
import com.backend.tl1system_fwf_logistics_spring.app.cargoService.model.CargoService;
import com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.model.ChargeableOption;
import com.backend.tl1system_fwf_logistics_spring.app.commune.model.Commune;
import com.backend.tl1system_fwf_logistics_spring.app.company.model.Company;
import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.model.CompanyPaymentMethod;
import com.backend.tl1system_fwf_logistics_spring.app.country.model.Country;
import com.backend.tl1system_fwf_logistics_spring.app.currency.model.Currency;
import com.backend.tl1system_fwf_logistics_spring.app.customer.model.Customer;
import com.backend.tl1system_fwf_logistics_spring.app.district.model.District;
import com.backend.tl1system_fwf_logistics_spring.app.incoterm.model.Incoterm;
import com.backend.tl1system_fwf_logistics_spring.app.province.model.Province;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.model.ShippingTerm;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.model.ShippingTermStatus;
import com.backend.tl1system_fwf_logistics_spring.app.site.model.Site;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompany;
import com.backend.tl1system_fwf_logistics_spring.app.uom.model.Uom;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.village.model.Village;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.util.*;
import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "cargo")
public class Cargo {

    private String referenceId;
    private String referenceCode;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID cargoId;

    private String cargoCode;
    private String cargoTrackingNumber;
    private String mblNumber;
    private String hblNumber;
    private String jobNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_company_id")
    private SubCompany subCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operation_branch_id")
    private Branch operationBranch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "final_destination_agent_id")
    private Agent finalDestinationAgent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cargo_service_id")
    private CargoService cargoService;

    private Integer serviceStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_term_id")
    private ShippingTerm shippingTerm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_term_status_id")
    private ShippingTermStatus shippingTermStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incoterm_id")
    private Incoterm incoterm;

    private String shipper;
    private String shipperName;
    private String shipperPhoneNumber;
    private String shipperEmail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipper_country_id")
    private Country shipperCountry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipper_province_id")
    private Province shipperProvince;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipper_district_id")
    private District shipperDistrict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipper_commune_id")
    private Commune shipperCommune;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipper_village_id")
    private Village shipperVillage;

    private String shipperAddress;

    private String consignee;
    private String consigneeName;
    private String consigneePhoneNumber;
    private String consigneeEmail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_country_id")
    private Country consigneeCountry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_province_id")
    private Province consigneeProvince;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_district_id")
    private District consigneeDistrict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_commune_id")
    private Commune consigneeCommune;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_village_id")
    private Village consigneeVillage;

    private String consigneeAddress;

    private String notifyParty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_receipt_country_id")
    private Country placeOfReceiptCountry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_receipt_province_id")
    private Province placeOfReceiptProvince;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_receipt_district_id")
    private District placeOfReceiptDistrict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_receipt_commune_id")
    private Commune placeOfReceiptCommune;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_receipt_village_id")
    private Village placeOfReceiptVillage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loading_site_id")
    private Site loadingSite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discharge_site_id")
    private Site dischargeSite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_delivery_country_id")
    private Country placeOfDeliveryCountry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_delivery_province_id")
    private Province placeOfDeliveryProvince;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_delivery_district_id")
    private District placeOfDeliveryDistrict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_delivery_commune_id")
    private Commune placeOfDeliveryCommune;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_of_delivery_village_id")
    private Village placeOfDeliveryVillage;

    private String preCarriageBy;
    private String finalDestinationCarrierName;
    private String finalDestinationVoyageNumber;
    private Integer totalPackageAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uom_id")
    private Uom uom;

    private Integer totalPieceAmount;
    private Double totalWeight;
    private Double totalCbm;
    private LocalDateTime originDepartureAt;
    private LocalDateTime finalEtaDestinationAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "freight_currency_id")
    private Currency freightCurrency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_payment_method_id")
    private CompanyPaymentMethod companyPaymentMethod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chargeable_option_id")
    private ChargeableOption chargeableOption;

    private Integer issuedBillStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issued_bill_branch_id")
    private Branch issuedBillBranch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issued_bill_by")
    private UserAuth issuedBillBy;

    private LocalDateTime issuedBillAt;

    private Integer cargoClosedStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cargo_closed_by")
    private UserAuth cargoClosedBy;

    private LocalDateTime cargoClosedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_cargo_check_point_id")
    private CargoCheckPoint lastCargoCheckPoint;

    private String shippingMark;
    private String cargoRemark;
    private String description;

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

    @OneToMany(mappedBy = "cargo")
    private List<CargoContainer> cargoContainers;

    @OneToMany(mappedBy = "cargo")
    private List<CargoRoute> cargoRoutes;

    @OneToMany(mappedBy = "cargo")
    private List<CargoInvoiceStatement> cargoInvoiceStatements;

    @Transient
    private List<UUID> deletedCargoContainerIds;
    @Transient
    private List<UUID> deletedCargoRouteIds;


}