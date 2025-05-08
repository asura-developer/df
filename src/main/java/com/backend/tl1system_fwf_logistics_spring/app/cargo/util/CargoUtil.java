package com.backend.tl1system_fwf_logistics_spring.app.cargo.util;

import com.backend.tl1system_fwf_logistics_spring.app.cargo.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.cargo.repository.CargoRepository;

import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainer;
import com.backend.tl1system_fwf_logistics_spring.app.cargoService.model.CargoService;
import com.backend.tl1system_fwf_logistics_spring.app.cargoService.repository.CargoServiceRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.model.ShippingTermStatus;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.repository.ShippingTermStatusRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import org.apache.ibatis.jdbc.SQL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
public class CargoUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CargoRepository cargoRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CargoMapStruct cargoMapStruct;
    private SqlUtil sqlUtil;
    private CargoServiceRepository cargoServiceRepository;
    private ShippingTermStatusRepository shippingTermStatusRepository;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCargoRepository(CargoRepository cargoRepository) {
        this.cargoRepository = cargoRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCargoMapStruct(CargoMapStruct cargoMapStruct) {
        this.cargoMapStruct = cargoMapStruct;
    }
    @Autowired
    public void setSqlUtil(SqlUtil sqlUtil) {
        this.sqlUtil = sqlUtil;
    }
    @Autowired
    public void setCargoServiceRepository(CargoServiceRepository cargoServiceRepository) {
        this.cargoServiceRepository = cargoServiceRepository;
    }
    @Autowired
    public void setShippingTermStatusRepository(ShippingTermStatusRepository shippingTermStatusRepository) {
        this.shippingTermStatusRepository = shippingTermStatusRepository;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    private String generateCargoTrackingNumber() {

        Long accountNumber;

        do {

            accountNumber = new Random().nextLong(1000000000001L, 9999999999999L);

        } while (sqlUtil.findRecordExistString("cargo", "cargo_tracking_number", Long.toString(accountNumber)));

        return String.valueOf(accountNumber);
    }
    private String generateCargoContainerTrackingNumber() {

        Long accountNumber;

        do {

            accountNumber = new Random().nextLong(1000000000001L, 9999999999999L);

        } while (sqlUtil.findRecordExistString("cargo_container", "cargo_container_tracking_number", Long.toString(accountNumber)));

        return String.valueOf(accountNumber);
    }
    private String generateShipmentTrackingNumber() {

        Long accountNumber;

        do {

            accountNumber = new Random().nextLong(1000000000001L, 9999999999999L);

        } while (sqlUtil.findRecordExistString("shipment", "shipment_tracking_number", Long.toString(accountNumber)));

        return String.valueOf(accountNumber);
    }


    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CargoFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
    //    filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());

        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 501) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public List<String> generateListingFields(Headers headers, List<String> requestFields, List<Map<String, String>> sorting, Integer convertTimezoneStatus){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();
        List<String> fieldGenerated = new ArrayList<>();

        // Default Field
        fields = listingDefaultFields(headers);

        if(requestFields != null) {

            if (requestFields.size() == 1 && requestFields.get(0).equals("*")) {

                fields = listingAllFields(headers);

            } else {

                if(sorting != null) {

                    // Merge requestFields + sortingField
                    for (Map<String, String> stringStringMap : sorting) {

                        requestFields.add(stringStringMap.get("field"));
                    }
                }

                // Add required fields
                for (String requestField : requestFields) {

                    switch (requestField) {

                        default:
                            break;
                    }
                }
            }
        }

        // Unique fields
        HashSet<String> tableFields = new HashSet<>(fields);
        fieldGenerated = new ArrayList<>(new HashSet<>(tableFields));

        return fieldGenerated;
    }


    public List<Map<String, String>> generateListingSorting(List<Map<String, String>> sorting){

        List<Map<String, String>> sortFields = new ArrayList<>();

        if(sorting != null) {

            for (Map<String, String> sort : sorting) {

                switch (sort.get("field")) {

                    case "":
                        sort.put("field", "");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCargoId(Headers headers, UUID cargoId, Boolean isCheckedExist) {

        String language = appUtil.getLanguage(headers);

        SQL sql = new SQL();

        sql.FROM("");

        sql.WHERE("");

        sql.SELECT("");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();


            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            if (isCheckedExist) {

                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ID_NOT_FOUND");
            }
        }

        return null;
    }

    public Cargo cargoCreateDtoToCargo(CargoCreateDto createDto){

        Cargo cargo = cargoMapStruct.cargoCreateDtoToCargo(createDto);

        if (createDto.customerId() == null) {
            cargo.setCustomer(null);
        }
        if (createDto.agentId() == null) {
            cargo.setAgent(null);
        }
        if (createDto.cargoServiceId() == null) {
            cargo.setCargoService(null);
        }
        if (createDto.shippingTermStatusId() == null) {
            cargo.setShippingTermStatus(null);
        }
        if (createDto.incotermId() == null) {
            cargo.setIncoterm(null);
        }

        if (createDto.shipperCountryId() == null) {
            cargo.setShipperCountry(null);
        }
        if (createDto.shipperProvinceId() == null) {
            cargo.setShipperProvince(null);
        }
        if (createDto.shipperDistrictId() == null) {
            cargo.setShipperDistrict(null);
        }
        if (createDto.shipperCommuneId() == null) {
            cargo.setShipperCommune(null);
        }
        if (createDto.shipperVillageId() == null) {
            cargo.setShipperVillage(null);
        }

        if (createDto.consigneeCountryId() == null) {
            cargo.setConsigneeCountry(null);
        }
        if (createDto.consigneeProvinceId() == null) {
            cargo.setConsigneeProvince(null);
        }
        if (createDto.consigneeDistrictId() == null) {
            cargo.setConsigneeDistrict(null);
        }
        if (createDto.consigneeCommuneId() == null) {
            cargo.setConsigneeCommune(null);
        }
        if (createDto.consigneeVillageId() == null) {
            cargo.setConsigneeVillage(null);
        }

        if (createDto.placeOfReceiptCountryId() == null) {
            cargo.setPlaceOfReceiptCountry(null);
        }
        if (createDto.placeOfReceiptProvinceId() == null) {
            cargo.setPlaceOfReceiptProvince(null);
        }
        if (createDto.placeOfReceiptDistrictId() == null) {
            cargo.setPlaceOfReceiptDistrict(null);
        }
        if (createDto.placeOfReceiptCommuneId() == null) {
            cargo.setPlaceOfReceiptCommune(null);
        }
        if (createDto.placeOfReceiptVillageId() == null) {
            cargo.setPlaceOfReceiptVillage(null);
        }

        if (createDto.loadingSiteId() == null) {
            cargo.setLoadingSite(null);
        }
        if (createDto.dischargeSiteId() == null) {
            cargo.setDischargeSite(null);
        }

        if (createDto.placeOfDeliveryCountryId() == null) {
            cargo.setPlaceOfDeliveryCountry(null);
        }
        if (createDto.placeOfDeliveryProvinceId() == null) {
            cargo.setPlaceOfDeliveryProvince(null);
        }
        if (createDto.placeOfDeliveryDistrictId() == null) {
            cargo.setPlaceOfDeliveryDistrict(null);
        }
        if (createDto.placeOfDeliveryCommuneId() == null) {
            cargo.setPlaceOfDeliveryCommune(null);
        }
        if (createDto.placeOfDeliveryVillageId() == null) {
            cargo.setPlaceOfDeliveryVillage(null);
        }

        if (createDto.uomId() == null) {
            cargo.setUom(null);
        }
        if (createDto.freightCurrencyId() == null) {
            cargo.setFreightCurrency(null);
        }
        if (createDto.companyPaymentMethodId() == null) {
            cargo.setCompanyPaymentMethod(null);
        }
        if (createDto.chargeableOptionId() == null) {
            cargo.setChargeableOption(null);
        }

        return cargo;
    }

    public Cargo cargoUpdateDtoToCargo(CargoUpdateDto updateDto){

        return cargoMapStruct.cargoUpdateDtoToCargo(updateDto);
    }

    public void createValidation(Headers headers, CargoCreateDto cargoCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CargoUpdateDto cargoUpdateDto){
        //LOGIC HERE
    }
    public Cargo data(Headers headers, Cargo cargo, Integer updateStatus){

        Cargo data = null;

        CargoService cargoService = (cargo.getCargoService() != null && cargo.getCargoService().getCargoServiceId() != null) ? cargoServiceRepository.findByCargoServiceIdActive(cargo.getCargoService().getCargoServiceId()) : null;
        ShippingTermStatus shippingTermStatus = (cargo.getShippingTermStatus() != null && cargo.getShippingTermStatus().getShippingTermStatusId() != null) ?  shippingTermStatusRepository.findByShippingTermStatusIdActive(cargo.getShippingTermStatus().getShippingTermStatusId()) : null;

        if (updateStatus == 0){
            data = new Cargo();
            data.setCompany(headers.getCompany());
            data.setSubCompany(headers.getSubCompany());
            data.setCompany(headers.getCompany());
            data.setBranch(headers.getOperatedBranch());
            data.setOperationBranch(headers.getCurrentBranch());

            data.setCargoTrackingNumber(generateCargoTrackingNumber());
            data.setMblNumber(cargo.getMblNumber());
            data.setHblNumber(cargo.getHblNumber());
            data.setJobNumber(cargo.getJobNumber());


            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {
            data = cargoRepository.findByCargoId(cargo.getCargoId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setCustomer(cargo.getCustomer());
        data.setAgent(cargo.getAgent());
        data.setCargoService(cargoService);
        data.setServiceStatus(cargoService != null ? cargoService.getServiceStatus() : null);
        data.setShippingTerm(cargo.getShippingTerm());
        data.setShippingTerm(shippingTermStatus != null ? shippingTermStatus.getShippingTerm() : null);
        data.setShippingTermStatus(shippingTermStatus);
        data.setIncoterm(cargo.getIncoterm());

        data.setShipper(cargo.getShipper());
        data.setShipperName(cargo.getShipperName());
        data.setShipperPhoneNumber(cargo.getShipperPhoneNumber());
        data.setShipperEmail(cargo.getShipperEmail());
        data.setShipperCountry(cargo.getShipperCountry());
        data.setShipperProvince(cargo.getShipperProvince());
        data.setShipperDistrict(cargo.getShipperDistrict());
        data.setShipperCommune(cargo.getShipperCommune());
        data.setShipperVillage(cargo.getShipperVillage());
        data.setShipperAddress(cargo.getShipperAddress());

        data.setConsignee(cargo.getConsignee());
        data.setConsigneeName(cargo.getConsigneeName());
        data.setConsigneePhoneNumber(cargo.getConsigneePhoneNumber());
        data.setConsigneeEmail(cargo.getConsigneeEmail());
        data.setConsigneeCountry(cargo.getConsigneeCountry());
        data.setConsigneeProvince(cargo.getConsigneeProvince());
        data.setConsigneeDistrict(cargo.getConsigneeDistrict());
        data.setConsigneeCommune(cargo.getConsigneeCommune());
        data.setConsigneeVillage(cargo.getConsigneeVillage());
        data.setConsigneeAddress(cargo.getConsigneeAddress());

        data.setNotifyParty(cargo.getNotifyParty());

        data.setPlaceOfReceiptCountry(cargo.getPlaceOfReceiptCountry());
        data.setPlaceOfReceiptProvince(cargo.getPlaceOfReceiptProvince());
        data.setPlaceOfReceiptDistrict(cargo.getPlaceOfReceiptDistrict());
        data.setPlaceOfReceiptCommune(cargo.getPlaceOfReceiptCommune());
        data.setPlaceOfReceiptVillage(cargo.getPlaceOfReceiptVillage());

        data.setLoadingSite(cargo.getLoadingSite());
        data.setDischargeSite(cargo.getDischargeSite());

        data.setPlaceOfDeliveryCountry(cargo.getPlaceOfDeliveryCountry());
        data.setPlaceOfDeliveryProvince(cargo.getPlaceOfDeliveryProvince());
        data.setPlaceOfDeliveryDistrict(cargo.getPlaceOfDeliveryDistrict());
        data.setPlaceOfDeliveryCommune(cargo.getPlaceOfDeliveryCommune());
        data.setPlaceOfDeliveryVillage(cargo.getPlaceOfDeliveryVillage());

        data.setPreCarriageBy(cargo.getPreCarriageBy());
        data.setUom(cargo.getUom());

        data.setFinalDestinationCarrierName(cargo.getFinalDestinationCarrierName());
        data.setFinalDestinationVoyageNumber(cargo.getFinalDestinationVoyageNumber());

        data.setTotalWeight(cargo.getTotalWeight());
        data.setTotalCbm(cargo.getTotalCbm());

        data.setFreightCurrency(cargo.getFreightCurrency());
        data.setCompanyPaymentMethod(cargo.getCompanyPaymentMethod());
        data.setChargeableOption(cargo.getChargeableOption());

        // After issued cannot remove issue
        Cargo cargoIssued = cargo.getCargoId() != null ? cargoRepository.findCargoIssuedByCargoId(cargo.getCargoId()) : null;

        if (cargoIssued == null) {
            int issuedStatus = cargo.getIssuedBillStatus() == 1 ? 1 : 0;
            data.setIssuedBillStatus(issuedStatus);
            data.setIssuedBillBranch(issuedStatus == 1 ? headers.getCurrentBranch() : null);
            data.setIssuedBillBy(issuedStatus == 1 ? headers.getOperatedBy() : null);
            data.setIssuedBillAt(issuedStatus == 1 ? headers.getOperatedAt() : null);
        }

        data.setShippingMark(cargo.getShippingMark());
        data.setCargoRemark(cargo.getCargoRemark());
        data.setDescription(cargo.getDescription());

        data.setActiveAt(headers.getOperatedAt());
        data.setExpireAt(null);
        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(1);
        data.setDeletedStatus(0);

        List<CargoContainer> cargoContainers = cargo.getCargoContainers() != null ? cargo.getCargoContainers() : new ArrayList<>();

        for (CargoContainer cargoContainer : cargoContainers){

            cargoContainer.setCargoContainerTrackingNumber(generateCargoContainerTrackingNumber());


            Integer totalPackageAmount = 0;
            for (Shipment shipment : cargoContainer.getShipments()) {
                shipment.setShipmentTrackingNumber(generateShipmentTrackingNumber());
                shipment.setUom(data.getUom());
                totalPackageAmount += shipment.getPackageAmount() != null ? shipment.getPackageAmount() : 0;
            }

            cargoContainer.setTotalPackageAmount(totalPackageAmount);
            cargoContainer.setUom(data.getUom());

        }

        data.setCargoContainers(cargoContainers);

        return data;
    }
}


