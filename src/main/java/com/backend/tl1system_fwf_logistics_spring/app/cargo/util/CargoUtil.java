package com.backend.tl1system_fwf_logistics_spring.app.cargo.util;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.Branch;
import com.backend.tl1system_fwf_logistics_spring.app.cargo.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.cargo.repository.CargoRepository;

import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainer;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.model.CargoContainerSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.repository.CargoContainerRepository;
import com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.model.CargoInvoiceStatement;
import com.backend.tl1system_fwf_logistics_spring.app.cargoInvoiceStatement.model.CargoInvoiceStatementSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model.CargoRoute;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.model.CargoRouteSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.repository.CargoRouteRepository;
import com.backend.tl1system_fwf_logistics_spring.app.cargoService.model.CargoService;
import com.backend.tl1system_fwf_logistics_spring.app.cargoService.repository.CargoServiceRepository;
import com.backend.tl1system_fwf_logistics_spring.app.cargoServiceOption.model.CargoServiceOption;
import com.backend.tl1system_fwf_logistics_spring.app.cargoServiceOption.repository.CargoServiceOptionRepository;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.currency.model.Currency;
import com.backend.tl1system_fwf_logistics_spring.app.currencyRate.model.CurrencyRate;
import com.backend.tl1system_fwf_logistics_spring.app.currencyRate.repository.CurrencyRateRepository;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.ShipmentSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.model.ShippingMethod;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.model.ShippingTermStatus;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.repository.ShippingTermStatusRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.experimental.ExtensionMethod;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
@ExtensionMethod(Extension.class)
public class CargoUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CargoRepository cargoRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CargoMapStruct cargoMapStruct;
    private SqlUtil sqlUtil;
    private CountryUtil countryUtil;
    private CargoServiceRepository cargoServiceRepository;
    private ShippingTermStatusRepository shippingTermStatusRepository;
    private CargoContainerRepository cargoContainerRepository;
    private CargoServiceOptionRepository cargoServiceOptionRepository;
    private CurrencyRateRepository currencyRateRepository;
    private CargoRouteRepository cargoRouteRepository;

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
    public void setCountryUtil(CountryUtil countryUtil) {
        this.countryUtil = countryUtil;
    }

    @Autowired
    public void setCargoServiceRepository(CargoServiceRepository cargoServiceRepository) {
        this.cargoServiceRepository = cargoServiceRepository;
    }
    @Autowired
    public void setShippingTermStatusRepository(ShippingTermStatusRepository shippingTermStatusRepository) {
        this.shippingTermStatusRepository = shippingTermStatusRepository;
    }
    @Autowired
    public void setCargoContainerRepository(CargoContainerRepository cargoContainerRepository) {
        this.cargoContainerRepository = cargoContainerRepository;
    }
    @Autowired
    public void setCargoServiceOptionRepository(CargoServiceOptionRepository cargoServiceOptionRepository) {
        this.cargoServiceOptionRepository = cargoServiceOptionRepository;
    }
    @Autowired
    public void setCurrencyRateRepository(CurrencyRateRepository currencyRateRepository) {
        this.currencyRateRepository = currencyRateRepository;
    }
    @Autowired
    public void setCargoRouteRepository(CargoRouteRepository cargoRouteRepository) {
        this.cargoRouteRepository = cargoRouteRepository;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cag.cargo_id");
        fields.add("cag.cargo_tracking_number");
        fields.add("cag.mbl_number");
        fields.add("cag.hbl_number");
        fields.add("cag.job_number");
        fields.add("cag.bl_code");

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
    private String generateCargoRouteTrackingNumber() {

        Long accountNumber;

        do {

            accountNumber = new Random().nextLong(1000000000001L, 9999999999999L);

        } while (sqlUtil.findRecordExistString("cargo_route", "cargo_route_tracking_number", Long.toString(accountNumber)));

        return String.valueOf(accountNumber);
    }
    private void routeValidation(Headers headers, UUID cargoServiceId, List<CargoRouteSaveDto> routes){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        List<CargoServiceOption> cargoServiceOptions = cargoServiceOptionRepository.findByCargoServiceId(cargoServiceId);

        List<UUID> shippingMethodIds = !cargoServiceOptions.isEmpty() ? cargoServiceOptions.stream().map(CargoServiceOption::getShippingMethod).map(ShippingMethod::getShippingMethodId).toList() : new ArrayList<>();

        if (!routes.isEmpty()) {

            int index = 0;

            for (CargoRouteSaveDto route : routes) {

                if (cargoServiceId == null){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CARGO_SERVICE_ID_REQUIRED");
                    break;
                }

                if (Strings.isNotBlank(route.hblNumber())) {

                    CargoRoute cargoRoute;
                    if (route.cargoRouteId() == null) {
                        cargoRoute = cargoRouteRepository.findByHBLNumber(route.hblNumber());
                    } else {
                        cargoRoute = cargoRouteRepository.findByHBLNumber(route.hblNumber(), route.cargoRouteId());
                    }
                    if (cargoRoute != null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "HBL_NUMBER_ALREADY_EXIST") + " :(Route: " + (index + 1) + ").";

                        break;
                    }
                }

                if (!shippingMethodIds.contains(route.shippingMethodId())) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "INVALID_SHIPPING_METHOD");
                    break;
                }

                if ((route.etdAt() != null && route.etaAt() != null) && route.etdAt().isAfter(route.etaAt())) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ETD_MUST_BE_LESS_THAN_ETA") + " :(Route: " + (index + 1) + ")";
                    break;
                }

                if (index > 0){
                    for (int i = index - 1; i >= 0 ; i--) {
                        if ((route.etdAt() != null && routes.get(i).etaAt() != null) && route.etdAt().isBefore(routes.get(i).etaAt())) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ETD_MUST_BE_GREATER_THAN_ETA") + " :(Route: " + (index + 1) + " & Route: " + (i + 1) + ")";
                            break;
                        }
                    }
                }

                if (errStatus) {
                    break;
                }

                index++;
            }
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    private void originDestinationValidation(Headers headers, UUID cargoServiceId, UUID originCountryId, UUID destinationCountryId){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (cargoServiceId != null) {

            CargoService cargoService = cargoServiceRepository.findByCargoServiceIdActive(cargoServiceId);
            Branch currentBranch = headers.getCurrentBranch();
            Map<String, Object> operationCountry = countryUtil.getSelectionByCountryId(headers, currentBranch.getCountry().getCountryId(), false);

            if (cargoService != null) {

                if(originCountryId != null && originCountryId.equals(destinationCountryId)){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ORIGIN_DESTINATION_MUST_BE_DIFFERENT");
                }

                if (!errStatus) {

                    // IMPORT
                    if (cargoService.getServiceStatus() == 1) {
                        if (destinationCountryId != null) {
                            if (!currentBranch.getCountry().getCountryId().equals(destinationCountryId)) {
                                errStatus = true;
                                errCode = HttpStatus.BAD_REQUEST;
                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DESTINATION_COUNTRY_MUST_BE_IN") + " " + operationCountry.get("countryTitle");
                            }
                        }
                    }
                    // EXPORT
                    else if (cargoService.getServiceStatus() == 2) {
                        if (originCountryId != null) {
                            if (!currentBranch.getCountry().getCountryId().equals(originCountryId)) {
                                errStatus = true;
                                errCode = HttpStatus.BAD_REQUEST;
                                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ORIGIN_COUNTRY_MUST_BE_IN") + " " + operationCountry.get("countryTitle");
                            }
                        }
                    }
                }
            }
            else {
                errStatus = true;
                errCode = HttpStatus.NOT_FOUND;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CARGO_SERVICE_ID_NOT_FOUND");
            }

        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CargoFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        filter.put("mblNumbers", filterDto != null && filterDto.mblNumbers() != null ? filterDto.mblNumbers() : new ArrayList<>());
        filter.put("hblNumbers", filterDto != null && filterDto.hblNumbers() != null ? filterDto.hblNumbers() : new ArrayList<>());
        filter.put("jobNumbers", filterDto != null && filterDto.jobNumbers() != null ? filterDto.jobNumbers() : new ArrayList<>());
        filter.put("customerIds", filterDto != null && filterDto.customerIds() != null ? filterDto.customerIds() : new ArrayList<>());
        filter.put("finalDestinationAgentIds", filterDto != null && filterDto.finalDestinationAgentIds() != null ? filterDto.finalDestinationAgentIds() : new ArrayList<>());
        filter.put("cargoServiceIds", filterDto != null && filterDto.cargoServiceIds() != null ? filterDto.cargoServiceIds() : new ArrayList<>());

        filter.put("createdFromAt", filterDto != null && filterDto.createdFromAt() != null ? filterDto.createdFromAt() : null);
        filter.put("createdToAt", filterDto != null && filterDto.createdToAt() != null ? filterDto.createdToAt() : null);

//        filter.put("activeStatus", filterDto != null ? filterDto.activeStatus() : null);
//        filter.put("enableStatus", filterDto != null ? filterDto.enableStatus() : null);

        filter.put("pageNum", pageNum != null && pageNum > 0 ? pageNum : 1);
        filter.put("pageSize", isAllRecord ? 0 : (pageSize != null && (pageSize > 0 && pageSize < 501) ? pageSize : 25));
        // 25, 50, 100, 250, 500

        return filter;
    }

    public Map<String, Object> generateCustomerCargoBillFilter(Headers headers, CustomerCargoBillFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();

        filter.put("cargoId", filterDto != null ? filterDto.cargoId() : null);
        filter.put("cargoRouteIds", filterDto != null && filterDto.cargoRouteIds() != null ? filterDto.cargoRouteIds() : new ArrayList<>());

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

                        case "customer":
                            fields.add("csm.customer_id");
                            fields.add("csm.account_number");
                            fields.add("csm.username");
                            fields.add("csm.customer_name");
                            fields.add("csm.full_name");
                            break;

                        case "finalDestinationAgent":
                            fields.add("agn.agent_id");
                            fields.add("agn.agent_code");
                            fields.add("agn.agent_name");
                            break;

                        case "cargoService":
                            fields.add("cgs.cargo_service_id");
                            fields.add("cgs.cargo_service_code");
                            fields.add("COALESCE(cgst.cargo_service_title, cgs.cargo_service_title) as cargo_service_title_lang");
                            break;

                        case "shippingTerm":
                            fields.add("shptm.shipping_term_id");
                            fields.add("shptm.shipping_term_code");
                            fields.add("shptm.shipping_term_title");

                            fields.add("sts.shipping_term_status_id");
                            fields.add("sts.shipping_term_status_code");
                            fields.add("sts.shipping_term_status_title");
                            break;

                        case "incoterm":
                            fields.add("ico.incoterm_id");
                            fields.add("ico.incoterm_code");
                            fields.add("ico.incoterm_title");
                            break;

                        case "shipper":
                            fields.add("cag.shipper");
                            break;

                        case "checkPoint":
                            fields.add("chp.check_point_id");
                            fields.add("chp.check_point_code");
                            fields.add("chp.check_point_id");
                            fields.add("COALESCE(chpt.check_point_title, chp.check_point_title) as check_point_title_lang");
                            break;

                        case "shipperLocation":
                            fields.add("(spctr.country_id) as spctr_shipper_country_id");
                            fields.add("(spctr.country_code) as spctr_shipper_country_code");
                            fields.add("COALESCE(spctrt.country_title, spctr.country_title) as spctr_shipper_country_title_lang");

                            fields.add("(spprv.province_id) as spprv_shipper_province_id");
                            fields.add("(spprv.province_code) as spprv_shipper_province_code");
                            fields.add("COALESCE(spprvt.province_title, spprv.province_title) as spprv_shipper_province_title_lang");

                            fields.add("(spdst.district_id) as spdst_shipper_district_id");
                            fields.add("(spdst.district_code) as spdst_shipper_district_code");
                            fields.add("COALESCE(spdstt.district_title, spdst.district_title) as spdst_shipper_district_title_lang");

                            fields.add("(spcom.commune_id) as spcom_shipper_commune_id");
                            fields.add("(spcom.commune_code) as spcom_shipper_commune_code");
                            fields.add("COALESCE(spcomt.commune_title, spcom.commune_title) as spcom_shipper_commune_title_lang");

                            fields.add("(spvlg.village_id) as spvlg_shipper_village_id");
                            fields.add("(spvlg.village_code) as spvlg_shipper_village_code");
                            fields.add("COALESCE(spvlgt.village_title, spvlg.village_title) as spvlg_shipper_village_title_lang");
                            break;

                        case "consignee":
                            fields.add("cag.consignee");
                            break;

                        case "consigneeLocation":
                            fields.add("(cnctr.country_id) as cnctr_consignee_country_id");
                            fields.add("(cnctr.country_code) as cnctr_consignee_country_code");
                            fields.add("COALESCE(cnctrt.country_title, cnctr.country_title) as cnctr_consignee_country_title_lang");

                            fields.add("(cnprv.province_id) as cnprv_consignee_province_id");
                            fields.add("(cnprv.province_code) as cnprv_consignee_province_code");
                            fields.add("COALESCE(cnprvt.province_title, cnprv.province_title) as cnprv_consignee_province_title_lang");

                            fields.add("(cndst.district_id) as cndst_consignee_district_id");
                            fields.add("(cndst.district_code) as cndst_consignee_district_code");
                            fields.add("COALESCE(cndstt.district_title, cndst.district_title) as cndst_consignee_district_title_lang");

                            fields.add("(cncom.commune_id) as cncom_consignee_commune_id");
                            fields.add("(cncom.commune_code) as cncom_consignee_commune_code");
                            fields.add("COALESCE(cncomt.commune_title, cncom.commune_title) as cncom_consignee_commune_title_lang");

                            fields.add("(cnvlg.village_id) as cnvlg_consignee_village_id");
                            fields.add("(cnvlg.village_code) as cnvlg_consignee_village_code");
                            fields.add("COALESCE(cnvlgt.village_title, cnvlg.village_title) as cnvlg_consignee_village_title_lang");
                            break;


                        case "activeStatus":
                            fields.add("(" +
                                    "   case " +
                                    "       when cag.active_at <= now() and (cag.expire_at > now() or cag.expire_at is null) " +
                                    "           then 1 " +
                                    "       else 0" +
                                    "   end" +
                                    ") as active_status");
                            break;

                        case "enableStatus":
                            fields.add("cag.enable_status");
                            break;

                        case "createdInfo":
                            fields.add("(cag.created_by) as cag_created_by");
                            fields.add("(cagcrb.username) as cag_created_by_username");
                            fields.add("(cagcrb.full_name) as cag_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cag.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cag_created_at");
                            }
                            else {
                                fields.add("(cag.created_at) as cag_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cag.created_by) as cag_created_by");
                            fields.add("(cagcrb.username) as cag_created_by_username");
                            fields.add("(cagcrb.full_name) as cag_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cag.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cag_created_at");
                            }
                            else {
                                fields.add("(cag.created_at) as cag_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cag.updated_by) as cag_updated_by");
                            fields.add("(cagupb.username) as cag_updated_by_username");
                            fields.add("(cagupb.full_name) as cag_updated_by_full_name");
                            fields.add("(cag.updated_at) as cag_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cag.updated_by) as cag_updated_by");
                            fields.add("(cagupb.username) as cag_updated_by_username");
                            fields.add("(cagupb.full_name) as cag_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cag.updated_at) as cag_updated_at");
                            break;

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

                    case "createdBy":
                        sort.put("field", "cag.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cag.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cag.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cag.updated_at");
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

        if(!createDto.cargoContainers().isEmpty()){
            for (CargoContainer cargoContainer : cargo.getCargoContainers()){

                if (cargoContainer.getContainerSize().getContainerSizeId() == null){
                    cargoContainer.setContainerSize(null);
                }

                if(!cargoContainer.getShipments().isEmpty()){
                    for (Shipment shipment : cargoContainer.getShipments()){
                        if (shipment.getCommodity().getCommodityId() == null){
                            shipment.setCommodity(null);
                        }
                    }
                }
            }
        }

        if (!createDto.cargoRoutes().isEmpty()){

            for (CargoRoute cargoRoute : cargo.getCargoRoutes()) {

                if (cargoRoute.getCargo().getCargoId() == null){
                    cargoRoute.setCargo(null);
                }
                if (cargoRoute.getAgent().getAgentId() == null){
                    cargoRoute.setAgent(null);
                }

                if (cargoRoute.getOriginCountry().getCountryId() == null){
                    cargoRoute.setOriginCountry(null);
                }
                if (cargoRoute.getOriginProvince().getProvinceId() == null){
                    cargoRoute.setOriginProvince(null);
                }
                if (cargoRoute.getOriginDistrict().getDistrictId() == null){
                    cargoRoute.setOriginDistrict(null);
                }
                if (cargoRoute.getOriginCommune().getCommuneId() == null){
                    cargoRoute.setOriginCommune(null);
                }
                if (cargoRoute.getOriginVillage().getVillageId() == null){
                    cargoRoute.setOriginVillage(null);
                }

                if (cargoRoute.getDestinationCountry().getCountryId() == null){
                    cargoRoute.setDestinationCountry(null);
                }
                if (cargoRoute.getDestinationProvince().getProvinceId() == null){
                    cargoRoute.setDestinationProvince(null);
                }
                if (cargoRoute.getDestinationDistrict().getDistrictId() == null){
                    cargoRoute.setDestinationDistrict(null);
                }
                if (cargoRoute.getDestinationCommune().getCommuneId() == null){
                    cargoRoute.setDestinationCommune(null);
                }
                if (cargoRoute.getDestinationVillage().getVillageId() == null){
                    cargoRoute.setDestinationVillage(null);
                }

                if (cargoRoute.getShippingMethod().getShippingMethodId() == null){
                    cargoRoute.setShippingMethod(null);
                }
            }
        }

        return cargo;
    }

    public Cargo cargoUpdateDtoToCargo(CargoUpdateDto updateDto){

        Cargo cargo = cargoMapStruct.cargoUpdateDtoToCargo(updateDto);

        if (updateDto.customerId() == null) {
            cargo.setCustomer(null);
        }
        if (updateDto.cargoServiceId() == null) {
            cargo.setCargoService(null);
        }
        if (updateDto.shippingTermStatusId() == null) {
            cargo.setShippingTermStatus(null);
        }
        if (updateDto.incotermId() == null) {
            cargo.setIncoterm(null);
        }

        if (updateDto.shipperCountryId() == null) {
            cargo.setShipperCountry(null);
        }
        if (updateDto.shipperProvinceId() == null) {
            cargo.setShipperProvince(null);
        }
        if (updateDto.shipperDistrictId() == null) {
            cargo.setShipperDistrict(null);
        }
        if (updateDto.shipperCommuneId() == null) {
            cargo.setShipperCommune(null);
        }
        if (updateDto.shipperVillageId() == null) {
            cargo.setShipperVillage(null);
        }

        if (updateDto.consigneeCountryId() == null) {
            cargo.setConsigneeCountry(null);
        }
        if (updateDto.consigneeProvinceId() == null) {
            cargo.setConsigneeProvince(null);
        }
        if (updateDto.consigneeDistrictId() == null) {
            cargo.setConsigneeDistrict(null);
        }
        if (updateDto.consigneeCommuneId() == null) {
            cargo.setConsigneeCommune(null);
        }
        if (updateDto.consigneeVillageId() == null) {
            cargo.setConsigneeVillage(null);
        }

        if (updateDto.placeOfReceiptCountryId() == null) {
            cargo.setPlaceOfReceiptCountry(null);
        }
        if (updateDto.placeOfReceiptProvinceId() == null) {
            cargo.setPlaceOfReceiptProvince(null);
        }
        if (updateDto.placeOfReceiptDistrictId() == null) {
            cargo.setPlaceOfReceiptDistrict(null);
        }
        if (updateDto.placeOfReceiptCommuneId() == null) {
            cargo.setPlaceOfReceiptCommune(null);
        }
        if (updateDto.placeOfReceiptVillageId() == null) {
            cargo.setPlaceOfReceiptVillage(null);
        }

        if (updateDto.loadingSiteId() == null) {
            cargo.setLoadingSite(null);
        }
        if (updateDto.dischargeSiteId() == null) {
            cargo.setDischargeSite(null);
        }

        if (updateDto.placeOfDeliveryCountryId() == null) {
            cargo.setPlaceOfDeliveryCountry(null);
        }
        if (updateDto.placeOfDeliveryProvinceId() == null) {
            cargo.setPlaceOfDeliveryProvince(null);
        }
        if (updateDto.placeOfDeliveryDistrictId() == null) {
            cargo.setPlaceOfDeliveryDistrict(null);
        }
        if (updateDto.placeOfDeliveryCommuneId() == null) {
            cargo.setPlaceOfDeliveryCommune(null);
        }
        if (updateDto.placeOfDeliveryVillageId() == null) {
            cargo.setPlaceOfDeliveryVillage(null);
        }

        if (updateDto.uomId() == null) {
            cargo.setUom(null);
        }
        if (updateDto.freightCurrencyId() == null) {
            cargo.setFreightCurrency(null);
        }
        if (updateDto.companyPaymentMethodId() == null) {
            cargo.setCompanyPaymentMethod(null);
        }

        if(!updateDto.cargoContainers().isEmpty()){
            for (CargoContainer cargoContainer : cargo.getCargoContainers()){

                if (cargoContainer.getContainerSize().getContainerSizeId() == null){
                    cargoContainer.setContainerSize(null);
                }

                if(!cargoContainer.getShipments().isEmpty()){
                    for (Shipment shipment : cargoContainer.getShipments()){
                        if (shipment.getCommodity().getCommodityId() == null){
                            shipment.setCommodity(null);
                        }
                    }
                }
            }
        }

        if (!updateDto.cargoRoutes().isEmpty()){

            for (CargoRoute cargoRoute : cargo.getCargoRoutes()) {

                if (cargoRoute.getCargo().getCargoId() == null){
                    cargoRoute.setCargo(null);
                }
                if (cargoRoute.getAgent().getAgentId() == null){
                    cargoRoute.setAgent(null);
                }

                if (cargoRoute.getOriginCountry().getCountryId() == null){
                    cargoRoute.setOriginCountry(null);
                }
                if (cargoRoute.getOriginProvince().getProvinceId() == null){
                    cargoRoute.setOriginProvince(null);
                }
                if (cargoRoute.getOriginDistrict().getDistrictId() == null){
                    cargoRoute.setOriginDistrict(null);
                }
                if (cargoRoute.getOriginCommune().getCommuneId() == null){
                    cargoRoute.setOriginCommune(null);
                }
                if (cargoRoute.getOriginVillage().getVillageId() == null){
                    cargoRoute.setOriginVillage(null);
                }

                if (cargoRoute.getDestinationCountry().getCountryId() == null){
                    cargoRoute.setDestinationCountry(null);
                }
                if (cargoRoute.getDestinationProvince().getProvinceId() == null){
                    cargoRoute.setDestinationProvince(null);
                }
                if (cargoRoute.getDestinationDistrict().getDistrictId() == null){
                    cargoRoute.setDestinationDistrict(null);
                }
                if (cargoRoute.getDestinationCommune().getCommuneId() == null){
                    cargoRoute.setDestinationCommune(null);
                }
                if (cargoRoute.getDestinationVillage().getVillageId() == null){
                    cargoRoute.setDestinationVillage(null);
                }

                if (cargoRoute.getShippingMethod().getShippingMethodId() == null){
                    cargoRoute.setShippingMethod(null);
                }
            }
        }

        return cargo;
    }

    public Cargo cargoInvoiceStatementCreateDtoToCargo(CargoInvoiceStatementCreateDto createDto){

        Cargo cargo = cargoMapStruct.cargoInvoiceStatementCreateDtoToCargo(createDto);


        if (!createDto.cargoInvoiceStatements().isEmpty()){

            for (CargoInvoiceStatement cargoInvoiceStatement : cargo.getCargoInvoiceStatements()) {

                if (cargoInvoiceStatement.getInvoiceStatementType().getInvoiceStatementTypeId() == null){
                    cargoInvoiceStatement.setInvoiceStatementType(null);
                }

                if (cargoInvoiceStatement.getCompanyPaymentMethod().getCompanyPaymentMethodId() == null){
                    cargoInvoiceStatement.setCompanyPaymentMethod(null);
                }

                cargoInvoiceStatement.setTaxRate(cargoInvoiceStatement.getTaxRate() != null ? cargoInvoiceStatement.getTaxRate() : 0);
                cargoInvoiceStatement.setQuantity(cargoInvoiceStatement.getQuantity() != null ? cargoInvoiceStatement.getQuantity() : 0);
                cargoInvoiceStatement.setAmount(cargoInvoiceStatement.getAmount() != null ? cargoInvoiceStatement.getAmount() : 0);

            }
        }

        return cargo;
    }

    public void createValidation(Headers headers, CargoCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        Cargo cargo;

        cargo = cargoRepository.findByMblNumber(createDto.mblNumber());

        if (cargo != null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "MBL_NUMBER_ALREADY_EXIST");
        }

        if (!errStatus){

            cargo = cargoRepository.findByHblNumber(createDto.hblNumber());

            if (cargo != null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "HBL_NUMBER_ALREADY_EXIST");
            }
        }

        if (!errStatus){

            cargo = cargoRepository.findByJobNumber(createDto.jobNumber());

            if (cargo != null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "JOB_NUMBER_ALREADY_EXIST");
            }
        }

        if (!errStatus){

            cargo = cargoRepository.findByBLCode(createDto.blCode());

            if (cargo != null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "BL_CODE_ALREADY_EXIST");
            }
        }

        if (!errStatus){

            originDestinationValidation(headers, createDto.cargoServiceId(), createDto.shipperCountryId(), createDto.consigneeCountryId());

        }

        if (!errStatus && createDto.uomId() == null && !createDto.cargoContainers().isEmpty()){
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "UOM_ID_REQUIRED");
        }

        if (!errStatus){

            if (!createDto.cargoContainers().isEmpty()) {
                for (CargoContainerSaveDto containerSaveDto : createDto.cargoContainers()) {

                    if (!errStatus && containerSaveDto.containerNumber() == null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTAINER_NUMBER_REQUIRED");

                        break;
                    }

                    CargoContainer cargoContainer;

                    cargoContainer = cargoContainerRepository.findByContainerNumber(containerSaveDto.containerNumber());
                    if (!errStatus && cargoContainer != null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTAINER_NUMBER_ALREADY_EXIST") + " :(" + containerSaveDto.containerNumber() + ").";

                        break;
                    }

                    cargoContainer = cargoContainerRepository.findByContainerSealNumber(containerSaveDto.containerSealNumber());
                    if (!errStatus && cargoContainer != null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTAINER_SEAL_NUMBER_ALREADY_EXIST")  + " :(" + containerSaveDto.containerSealNumber() + ").";

                        break;
                    }


                    if (!errStatus) {
                        for (ShipmentSaveDto shipment : containerSaveDto.shipments()) {
                            if (shipment.dimensionLength() != null || shipment.dimensionWidth() != null || shipment.dimensionHeight() != null) {
                                if (shipment.dimensionLength() == null) {
                                    errStatus = true;
                                    errCode = HttpStatus.BAD_REQUEST;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DIMENSION_LENGTH_REQUIRED");
                                    break;
                                }
                                if (shipment.dimensionWidth() == null) {
                                    errStatus = true;
                                    errCode = HttpStatus.BAD_REQUEST;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DIMENSION_WIDTH_REQUIRED");
                                    break;
                                }
                                if (shipment.dimensionHeight() == null) {
                                    errStatus = true;
                                    errCode = HttpStatus.BAD_REQUEST;
                                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DIMENSION_HEIGHT_REQUIRED");
                                    break;
                                }
                            }
                        }
                    }

                }
            }
        }

        if (!errStatus && (!createDto.cargoRoutes().isEmpty())) {
            routeValidation(headers, createDto.cargoServiceId(), createDto.cargoRoutes());
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
    public void updateValidation(Headers headers, CargoUpdateDto updateDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (updateDto.cargoId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CARGO_ID_REQUIRED");
        }

        if (!errStatus) {

            Cargo cargo;

            cargo = cargoRepository.findByCargoId(updateDto.cargoId());
            if (cargo == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CARGO_ID_NOT_FOUND");
            }
            else {

                if (cargo.getCargoClosedStatus() != null && cargo.getCargoClosedStatus() == 1){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "OPERATION_CLOSED");
                }

                if (!errStatus && cargo.getFreightCurrency() != null && !cargo.getFreightCurrency().getCurrencyId().equals(updateDto.freightCurrencyId()) && !cargo.getCargoInvoiceStatements().isEmpty()) {

                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CURRENCY_CANNOT_BE_CHANGED");
                }



                Cargo cargoCheck;
                cargoCheck = cargoRepository.findByMblNumber(updateDto.mblNumber(), cargo.getCargoId());

                if (cargoCheck != null) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "MBL_NUMBER_ALREADY_EXIST");
                }

                if (!errStatus){

                    cargoCheck = cargoRepository.findByHblNumber(updateDto.hblNumber(), cargo.getCargoId());

                    if (cargoCheck != null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "HBL_NUMBER_ALREADY_EXIST");
                    }
                }

                if (!errStatus){

                    cargoCheck = cargoRepository.findByJobNumber(updateDto.jobNumber(), cargo.getCargoId());

                    if (cargoCheck != null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "JOB_NUMBER_ALREADY_EXIST");
                    }
                }

                if (!errStatus){

                    cargoCheck = cargoRepository.findByBLCode(updateDto.blCode(), cargo.getCargoId());

                    if (cargoCheck != null) {
                        errStatus = true;
                        errCode = HttpStatus.BAD_REQUEST;
                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "BL_CODE_ALREADY_EXIST");
                    }
                }

            }

            if (!errStatus){

                originDestinationValidation(headers, updateDto.cargoServiceId(), updateDto.shipperCountryId(), updateDto.consigneeCountryId());

            }

            if (!errStatus && updateDto.uomId() == null && !updateDto.cargoContainers().isEmpty()){
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "UOM_ID_REQUIRED");
            }

            if (!errStatus) {

                if (!updateDto.cargoContainers().isEmpty()) {
                    for (CargoContainerSaveDto containerSaveDto : updateDto.cargoContainers()) {

                        if (!errStatus && containerSaveDto.containerNumber() == null) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTAINER_NUMBER_REQUIRED");

                            break;
                        }

                        CargoContainer cargoContainer;


                        if (!errStatus && containerSaveDto.cargoContainerId() == null) {
                            cargoContainer = cargoContainerRepository.findByContainerNumber(containerSaveDto.containerNumber());
                        }
                        else {
                            cargoContainer = cargoContainerRepository.findByContainerNumber(containerSaveDto.containerNumber(), containerSaveDto.cargoContainerId());
                        }
                        if (!errStatus && cargoContainer != null) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTAINER_NUMBER_ALREADY_EXIST") + " :(" + containerSaveDto.containerNumber() + ").";

                            break;
                        }


                        if (!errStatus) {
                            if (containerSaveDto.cargoContainerId() == null) {
                                cargoContainer = cargoContainerRepository.findByContainerSealNumber(containerSaveDto.containerSealNumber());
                            } else {
                                cargoContainer = cargoContainerRepository.findByContainerSealNumber(containerSaveDto.containerSealNumber(), containerSaveDto.cargoContainerId());
                            }
                        }
                        if (!errStatus && cargoContainer != null) {
                            errStatus = true;
                            errCode = HttpStatus.BAD_REQUEST;
                            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CONTAINER_SEAL_NUMBER_ALREADY_EXIST") + " :(" + containerSaveDto.containerSealNumber() + ").";

                            break;
                        }

                        if (!errStatus) {
                            for (ShipmentSaveDto shipment : containerSaveDto.shipments()) {
                                if (shipment.dimensionLength() != null || shipment.dimensionWidth() != null || shipment.dimensionHeight() != null) {
                                    if (shipment.dimensionLength() == null) {
                                        errStatus = true;
                                        errCode = HttpStatus.BAD_REQUEST;
                                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DIMENSION_LENGTH_REQUIRED");
                                        break;
                                    }
                                    if (shipment.dimensionWidth() == null) {
                                        errStatus = true;
                                        errCode = HttpStatus.BAD_REQUEST;
                                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DIMENSION_WIDTH_REQUIRED");
                                        break;
                                    }
                                    if (shipment.dimensionHeight() == null) {
                                        errStatus = true;
                                        errCode = HttpStatus.BAD_REQUEST;
                                        errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "DIMENSION_HEIGHT_REQUIRED");
                                        break;
                                    }
                                }
                            }
                        }

                    }
                }
            }
        }

        if (!errStatus && (!updateDto.cargoRoutes().isEmpty())) {
            routeValidation(headers, updateDto.cargoServiceId(), updateDto.cargoRoutes());
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

    }

    public void createCargoInvoiceStatementValidation(Headers headers, CargoInvoiceStatementCreateDto createDto){

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        if (createDto.cargoId() == null) {
            errStatus = true;
            errCode = HttpStatus.BAD_REQUEST;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CARGO_ID_REQUIRED");
        }

        if (!errStatus) {

            Cargo cargo;

            cargo = cargoRepository.findByCargoId(createDto.cargoId());

            if (cargo == null) {
                errStatus = true;
                errCode = HttpStatus.BAD_REQUEST;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "CARGO_ID_NOT_FOUND");
            }
            else {

                if (cargo.getCargoClosedStatus() != null && cargo.getCargoClosedStatus() == 1){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "OPERATION_CLOSED");
                }

                if (!errStatus && cargo.getFreightCurrency() == null){
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PLEASE_CHOOSE_CURRENCY");
                }
            }
        }

        if (!errStatus) {
            for (CargoInvoiceStatementSaveDto statement : createDto.cargoInvoiceStatements()){
                if (statement.invoiceStatementTypeId() == null) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "STATEMENT_TYPE_ID_REQUIRED");
                    break;
                }
                if (Strings.isBlank(statement.invoiceStatementTitle())) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "STATEMENT_TITLE_REQUIRED");
                    break;
                }
                if (statement.companyPaymentMethodId() == null) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "COMPANY_PAYMENT_METHOD_ID_REQUIRED");
                    break;
                }
                if (statement.quantity() == null || statement.quantity() <= 0) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "QUANTITY_REQUIRED");
                    break;
                }
                if (statement.amount() == null || statement.amount() <= 0) {
                    errStatus = true;
                    errCode = HttpStatus.BAD_REQUEST;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "AMOUNT_REQUIRED");
                    break;
                }
            }
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }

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

            data.setCreatedBy(headers.getOperatedBy());
            data.setCreatedAt(headers.getOperatedAt());
        }
        else {
            data = cargoRepository.findByCargoId(cargo.getCargoId());
            data.setUpdatedBy(headers.getOperatedBy());
            data.setUpdatedAt(headers.getOperatedAt());
        }

        data.setMblNumber(cargo.getMblNumber().strAccept(20));
        data.setHblNumber(cargo.getHblNumber().strAccept(20));
        data.setJobNumber(cargo.getJobNumber().strAccept(20));
        data.setBlCode(cargo.getBlCode().strAccept(20));

        data.setCustomer(cargo.getCustomer());
        data.setCargoService(cargoService);
        data.setServiceStatus(cargoService != null ? cargoService.getServiceStatus() : null);
        data.setShippingTerm(cargo.getShippingTerm());
        data.setShippingTerm(shippingTermStatus != null ? shippingTermStatus.getShippingTerm() : null);
        data.setShippingTermStatus(shippingTermStatus);
        data.setIncoterm(cargo.getIncoterm());

        data.setShipper(cargo.getShipper().strAccept(300));
        data.setShipperName(cargo.getShipperName().strAccept(100));
        data.setShipperPhoneNumber(cargo.getShipperPhoneNumber().strAccept(100));
        data.setShipperEmail(cargo.getShipperEmail().strAccept(100));
        data.setShipperCountry(cargo.getShipperCountry());
        data.setShipperProvince(cargo.getShipperProvince());
        data.setShipperDistrict(cargo.getShipperDistrict());
        data.setShipperCommune(cargo.getShipperCommune());
        data.setShipperVillage(cargo.getShipperVillage());
        data.setShipperAddress(cargo.getShipperAddress().strAccept(250));

        data.setConsignee(cargo.getConsignee().strAccept(300));
        data.setConsigneeName(cargo.getConsigneeName().strAccept(100));
        data.setConsigneePhoneNumber(cargo.getConsigneePhoneNumber().strAccept(100));
        data.setConsigneeEmail(cargo.getConsigneeEmail().strAccept(100));
        data.setConsigneeCountry(cargo.getConsigneeCountry());
        data.setConsigneeProvince(cargo.getConsigneeProvince());
        data.setConsigneeDistrict(cargo.getConsigneeDistrict());
        data.setConsigneeCommune(cargo.getConsigneeCommune());
        data.setConsigneeVillage(cargo.getConsigneeVillage());
        data.setConsigneeAddress(cargo.getConsigneeAddress().strAccept(250));

        data.setNotifyParty(cargo.getNotifyParty().strAccept(250));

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

        data.setPreCarriageBy(cargo.getPreCarriageBy().strAccept(100));

        data.setFreightCurrency(cargo.getFreightCurrency());
        data.setCompanyPaymentMethod(cargo.getCompanyPaymentMethod());

        // After issued cannot remove issue
        Cargo cargoIssued = cargo.getCargoId() != null ? cargoRepository.findCargoIssuedByCargoId(cargo.getCargoId()) : null;

        if (cargoIssued == null) {
            int issuedStatus = cargo.getIssuedBillStatus() == 1 ? 1 : 0;
            data.setIssuedBillStatus(issuedStatus);
            data.setIssuedBillBranch(issuedStatus == 1 ? headers.getCurrentBranch() : null);
            data.setIssuedBillBy(issuedStatus == 1 ? headers.getOperatedBy() : null);
            data.setIssuedBillAt(issuedStatus == 1 ? headers.getOperatedAt() : null);
        }

        data.setShippingMark(cargo.getShippingMark().strAccept(500));
        data.setCargoRemark(cargo.getCargoRemark().strAccept(500));
        data.setDescription(cargo.getDescription());

        List<UUID> deletedCargoContainerIds = cargo.getDeletedCargoContainerIds() != null ? appUtil.excludeUUIDBlank(cargo.getDeletedCargoContainerIds()) : new ArrayList<>();
        List<CargoContainer> cargoContainers = cargo.getCargoContainers() != null ? cargo.getCargoContainers() : new ArrayList<>();

        List<UUID> deletedCargoRouteIds = cargo.getDeletedCargoRouteIds() != null ? appUtil.excludeUUIDBlank(cargo.getDeletedCargoRouteIds()) : new ArrayList<>();
        List<CargoRoute> cargoRoutes = cargo.getCargoRoutes() != null ? cargo.getCargoRoutes() : new ArrayList<>();

        int cargoTotalPackageAmount = 0;
        int cargoTotalPieceAmount = 0;
        double cargoTotalWeight = 0;
        double cargoTotalCbm = 0;

        // CONTAINER
        for (CargoContainer cargoContainer : cargoContainers){

            if (cargoContainer.getCargoContainerId() == null) {
                cargoContainer.setCargoContainerTrackingNumber(generateCargoContainerTrackingNumber());
            }

            // REMOVE DELETED CARGO CONTAINER ID ARRAY IF IT EXIST IN CARGO CONTAINER LIST
            boolean deleteExist = false;
            for (UUID deletedCargoContainerId : deletedCargoContainerIds) {

                if (deletedCargoContainerId.equals(cargoContainer.getCargoContainerId())) {

                    deleteExist = true;
                    break;

                }
            }

            if (deleteExist) {
                deletedCargoContainerIds = appUtil.removeArrayElement(deletedCargoContainerIds, cargoContainer.getCargoContainerId());
            }


            int totalPackageAmount = 0;
            int totalPieceAmount = 0;
            double totalWeightValue = 0;
            double totalCbmValue = 0;

            deleteExist = false;

            List<UUID> deletedShipmentIds = cargoContainer.getDeletedShipmentIds() != null ? appUtil.excludeUUIDBlank(cargoContainer.getDeletedShipmentIds()) : new ArrayList<>();

            for (Shipment shipment : cargoContainer.getShipments()) {

                for (UUID deletedShipmentId : deletedShipmentIds) {

                    if (deletedShipmentId.equals(shipment.getShipmentId())) {

                        deleteExist = true;
                        break;

                    }
                }

                if (deleteExist) {
                    deletedShipmentIds = appUtil.removeArrayElement(deletedShipmentIds, shipment.getShipmentId());
                }


                if (shipment.getShipmentId() == null) {
                    shipment.setShipmentTrackingNumber(generateShipmentTrackingNumber());
                }

                shipment.setCommodityRemark(shipment.getCommodityRemark().strAccept(100));
                shipment.setHsCode(shipment.getHsCode().strAccept(100));
                shipment.setUom(cargo.getUom());

                Double shipmentDimensionLength = shipment.getDimensionLength() != null ? appUtil.roundNumber(shipment.getDimensionLength(), 3) : null;
                Double shipmentDimensionWidth = shipment.getDimensionWidth() != null ? appUtil.roundNumber(shipment.getDimensionWidth(), 3) : null;
                Double shipmentDimensionHeight = shipment.getDimensionHeight() != null ? appUtil.roundNumber(shipment.getDimensionHeight(), 3) : null;
                Double shipmentDimensionVolume = null;
                Double shipmentVolumeCbm = null;
                Double shipmentWeightValue = shipment.getWeightValue() != null ? appUtil.roundNumber(shipment.getWeightValue(), 3) : 0;
                Double shipmentCbmValue = shipment.getCbmValue() != null ? appUtil.roundNumber(shipment.getCbmValue(), 3) : 0;

                shipment.setDimensionLength(shipmentDimensionLength);
                shipment.setDimensionWidth(shipmentDimensionWidth);
                shipment.setDimensionHeight(shipmentDimensionHeight);

                if (shipmentDimensionLength != null && shipmentDimensionWidth != null && shipmentDimensionHeight != null) {
                    shipmentDimensionVolume = shipmentDimensionLength * shipmentDimensionWidth * shipmentDimensionHeight;
                    shipmentVolumeCbm = shipmentDimensionVolume / 1000000;
                }
                shipment.setDimensionVolume(shipmentDimensionVolume);
                shipment.setVolumeCbm(shipmentVolumeCbm);
                shipment.setWeightValue(shipmentWeightValue > 0 ? shipmentWeightValue : null);
                shipment.setCbmValue(shipmentCbmValue > 0 ? shipmentCbmValue : null);

                totalPackageAmount += shipment.getPackageAmount() != null ? shipment.getPackageAmount() : 0;
                totalPieceAmount += shipment.getPieceAmount() != null ? shipment.getPieceAmount() : 0;

                totalWeightValue += shipmentWeightValue;
                totalCbmValue += shipmentCbmValue;
            }

            cargoContainer.setDeletedShipmentIds(cargo.getCargoId() != null ? deletedShipmentIds : new ArrayList<>());
            cargoContainer.setContainerNumber(cargoContainer.getContainerNumber().strAccept(50));
            cargoContainer.setContainerSealNumber(cargoContainer.getContainerSealNumber().strAccept(50));
            cargoContainer.setTotalPackageAmount(totalPackageAmount);
            cargoContainer.setUom(cargo.getUom());
            cargoContainer.setTotalPieceAmount(totalPieceAmount);
            cargoContainer.setTotalWeight(appUtil.roundNumber(totalWeightValue, 3));
            cargoContainer.setTotalCbm(appUtil.roundNumber(totalCbmValue, 3));

            cargoTotalPackageAmount += totalPackageAmount;
            cargoTotalPieceAmount += totalPieceAmount;
            cargoTotalWeight += totalWeightValue;
            cargoTotalCbm += totalCbmValue;

        }

        // ROUTE
        for (CargoRoute cargoRoute : cargoRoutes){

            // REMOVE DELETED CARGO ROUTE ID ARRAY IF IT EXIST IN CARGO ROUTE LIST
            boolean deleteExist = false;
            for (UUID deletedCargoRouteId : deletedCargoRouteIds) {

                if (deletedCargoRouteId.equals(cargoRoute.getCargoRouteId())) {

                    deleteExist = true;
                    break;

                }
            }

            if (deleteExist) {
                deletedCargoRouteIds = appUtil.removeArrayElement(deletedCargoRouteIds, cargoRoute.getCargoRouteId());
            }


            if(cargoRoute.getCargoRouteId() == null){
                cargoRoute.setCargoRouteTrackingNumber(generateCargoRouteTrackingNumber().strAccept(20));
                cargoRoute.setMblNumber(cargoRoute.getMblNumber().strAccept(20));
                cargoRoute.setHblNumber(cargoRoute.getHblNumber().strAccept(20));
                cargoRoute.setCarrierName(cargoRoute.getCarrierName().strAccept(100));
                cargoRoute.setVesselName(cargoRoute.getVesselName().strAccept(100));
                cargoRoute.setVoyageNumber(cargoRoute.getVoyageNumber().strAccept(100));
            }
        }

        data.setOriginDepartureAt(!cargoRoutes.isEmpty() ? cargoRoutes.get(0).getEtdAt() : null);
        data.setFinalDestinationAgent(!cargoRoutes.isEmpty() ? cargoRoutes.get(cargoRoutes.size() - 1).getAgent() : null);
        data.setFinalDestinationCarrierName(!cargoRoutes.isEmpty() ? cargoRoutes.get(cargoRoutes.size() - 1).getCarrierName() : null);
        data.setFinalDestinationVoyageNumber(!cargoRoutes.isEmpty() ? cargoRoutes.get(cargoRoutes.size() - 1).getVoyageNumber() : null);
        data.setFinalEtaDestinationAt(!cargoRoutes.isEmpty() ? cargoRoutes.get(cargoRoutes.size() - 1).getEtaAt() : null);

        data.setTotalPackageAmount(cargoTotalPackageAmount);
        data.setUom(cargo.getUom());
        data.setTotalPieceAmount(cargoTotalPieceAmount);
        data.setTotalWeight(appUtil.roundNumber(cargoTotalWeight, 3));
        data.setTotalCbm(appUtil.roundNumber(cargoTotalCbm, 3));

        data.setCargoContainers(cargoContainers);
        data.setDeletedCargoContainerIds(cargo.getCargoId() != null ? deletedCargoContainerIds : new ArrayList<>());

        data.setCargoRoutes(cargoRoutes);
        data.setDeletedCargoRouteIds(cargo.getCargoId() != null ? deletedCargoRouteIds : new ArrayList<>());

        data.setActiveAt(headers.getOperatedAt());
        data.setExpireAt(null);
        data.setOperationStatus(1);
        data.setVisibleStatus(1);
        data.setEnableStatus(1);
        data.setDeletedStatus(0);

        return data;
    }

    public Cargo cargoInvoiceStatementData(Headers headers, Cargo cargo){

        Cargo data = cargoRepository.findByCargoId(cargo.getCargoId());

        List<CargoInvoiceStatement> cargoInvoiceStatements = cargo.getCargoInvoiceStatements() != null ? cargo.getCargoInvoiceStatements() : new ArrayList<>();

        for (CargoInvoiceStatement cargoInvoiceStatement : cargoInvoiceStatements) {

            Currency currency = data.getFreightCurrency();

            CurrencyRate baseExchangeRate = currencyRateRepository.findByCurrencyIdActive(headers.getCompany().getCompanyId(), currency.getCurrencyId());
            CurrencyRate usdExchangeRate = currencyRateRepository.findByCurrencyIdActive(headers.getCompany().getCompanyId(), UUID.fromString("b1fc53ab-a2b7-41a9-afca-0c6d6760c111"));

            cargoInvoiceStatement.setCompany(headers.getCompany());
            cargoInvoiceStatement.setBranch(headers.getCurrentBranch());
            cargoInvoiceStatement.setCargo(cargo);
            cargoInvoiceStatement.setCurrency(currency);

            Double baseRate = baseExchangeRate.getRateExchange() != null ?  baseExchangeRate.getRateExchange() : 0;
            Double usdRate = usdExchangeRate.getRateExchange() != null ?  usdExchangeRate.getRateExchange() : 0;
            Double taxRate = cargoInvoiceStatement.getTaxRate() != null ? cargoInvoiceStatement.getTaxRate() : 0;
            Integer quantity = cargoInvoiceStatement.getQuantity() != null ? cargoInvoiceStatement.getQuantity() : 0;

            Double amount = cargoInvoiceStatement.getAmount() != null ? cargoInvoiceStatement.getAmount() : 0;
            Double amountUsd = (baseRate > 0 &&  usdRate > 0) ? amount / baseRate * usdRate : 0;

            Double taxAmount = amount * taxRate / 100;
            Double taxAmountUsd = (baseRate > 0 &&  usdRate > 0) ? taxAmount / baseRate * usdRate : 0;

            Double totalAmount = (amount + taxAmount) * quantity;
            Double totalAmountUsd = (baseRate > 0 &&  usdRate > 0) ? totalAmount / baseRate * usdRate : 0;

            cargoInvoiceStatement.setInvoiceStatementTitle(cargoInvoiceStatement.getInvoiceStatementTitle().strAccept(100));
            cargoInvoiceStatement.setTaxRate(taxRate);
            cargoInvoiceStatement.setTaxAmount(taxAmount);
            cargoInvoiceStatement.setTaxAmountUsd(taxAmountUsd);

            cargoInvoiceStatement.setAmount(amount);
            cargoInvoiceStatement.setAmountUsd(amountUsd);

            cargoInvoiceStatement.setTotalAmount(totalAmount);
            cargoInvoiceStatement.setTotalAmountUsd(totalAmountUsd);

            cargoInvoiceStatement.setRateExchange(baseRate);

            cargoInvoiceStatement.setCreatedBy(headers.getOperatedBy());
            cargoInvoiceStatement.setCreatedAt(headers.getOperatedAt());

            cargoInvoiceStatement.setActiveAt(headers.getOperatedAt());
            cargoInvoiceStatement.setExpireAt(null);
            cargoInvoiceStatement.setOperationStatus(1);
            cargoInvoiceStatement.setVisibleStatus(1);
            cargoInvoiceStatement.setEnableStatus(1);
            cargoInvoiceStatement.setDeletedStatus(0);

        }

        data.setCargoInvoiceStatements(cargoInvoiceStatements);

        return data;
    }

}


