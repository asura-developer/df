
package com.backend.tl1system_fwf_logistics_spring.app.cargo.repository;

import com.backend.tl1system_fwf_logistics_spring.app.agent.util.AgentUtil;
import com.backend.tl1system_fwf_logistics_spring.app.branch.util.BranchUtil;
import com.backend.tl1system_fwf_logistics_spring.app.cargo.util.CargoUtil;
import com.backend.tl1system_fwf_logistics_spring.app.cargoContainer.util.CargoContainerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.cargoRoute.util.CargoRouteUtil;
import com.backend.tl1system_fwf_logistics_spring.app.cargoService.util.CargoServiceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.util.ChargeableOptionUtil;
import com.backend.tl1system_fwf_logistics_spring.app.checkPoint.util.CheckPointUtil;
import com.backend.tl1system_fwf_logistics_spring.app.commune.util.CommuneUtil;
import com.backend.tl1system_fwf_logistics_spring.app.companyPaymentMethod.util.CompanyPaymentMethodUtil;
import com.backend.tl1system_fwf_logistics_spring.app.country.util.CountryUtil;
import com.backend.tl1system_fwf_logistics_spring.app.currency.util.CurrencyUtil;
import com.backend.tl1system_fwf_logistics_spring.app.customer.util.CustomerUtil;
import com.backend.tl1system_fwf_logistics_spring.app.district.util.DistrictUtil;
import com.backend.tl1system_fwf_logistics_spring.app.incoterm.util.IncotermUtil;
import com.backend.tl1system_fwf_logistics_spring.app.province.util.ProvinceUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shippingMethod.util.ShippingMethodUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTerm.util.ShippingTermUtil;
import com.backend.tl1system_fwf_logistics_spring.app.shippingTermStatus.util.ShippingTermStatusUtil;
import com.backend.tl1system_fwf_logistics_spring.app.site.util.SiteUtil;
import com.backend.tl1system_fwf_logistics_spring.app.uom.util.UomUtil;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.util.UserAuthUtil;
import com.backend.tl1system_fwf_logistics_spring.app.village.util.VillageUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;

import lombok.RequiredArgsConstructor;
import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class CargoDaoImpl implements CargoDao {

    private final AppUtil appUtil;
    private final SqlUtil sqlUtil;
    private final CargoUtil cargoUtil;
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthUtil userAuthUtil;
    private final CountryUtil countryUtil;
    private final ProvinceUtil provinceUtil;
    private final DistrictUtil districtUtil;
    private final CommuneUtil communeUtil;
    private final VillageUtil villageUtil;
    private final CustomerUtil customerUtil;
    private final AgentUtil agentUtil;
    private final CargoServiceUtil cargoServiceUtil;
    private final ShippingTermUtil shippingTermUtil;
    private final ShippingTermStatusUtil shippingTermStatusUtil;
    private final IncotermUtil incotermUtil;
    private final SiteUtil siteUtil;
    private final UomUtil uomUtil;
    private final CurrencyUtil currencyUtil;
    private final CompanyPaymentMethodUtil companyPaymentMethodUtil;
    private final ChargeableOptionUtil chargeableOptionUtil;
    private final CargoContainerUtil cargoContainerUtil;
    private final CargoRouteUtil cargoRouteUtil;
    private final ShippingMethodUtil shippingMethodUtil;
    private final BranchUtil branchUtil;
    private final CheckPointUtil checkPointUtil;

    private RowMapper<Map<String, Object>> listMapper(Headers headers, List<String> fields) {

        return (rs, rowNum) -> {

            List<String> listFields = headers.getRequestFields() != null ? headers.getRequestFields() : new ArrayList<>();

            Map<String, Object> objMap = new LinkedHashMap<>();

            // DEFAULT RESPONSE
            objMap.put("cargoId", appUtil.hasColumn(rs, "cargo_id"));
            objMap.put("cargoTrackingNumber", appUtil.hasColumn(rs, "cargo_tracking_number"));
            objMap.put("mblNumber", appUtil.hasColumn(rs, "mbl_number"));
            objMap.put("hblNumber", appUtil.hasColumn(rs, "hbl_number"));
            objMap.put("jobNumber", appUtil.hasColumn(rs, "job_number"));

            Map<String, Object> createdByMap = null;
            Map<String, Object> updatedByMap = null;

            Map<String, Object> countryMap = null;
            Map<String, Object> provinceMap = null;
            Map<String, Object> districtMap = null;
            Map<String, Object> communeMap = null;
            Map<String, Object> villageMap = null;

            if (!listFields.isEmpty()) {

                for (String field : listFields) {
                    switch (field) {

                        case "customer":
                            Map<String, Object> customerMap = new LinkedHashMap<>();
                            customerMap.put("customerId", appUtil.hasColumn(rs, "customer_id"));
                            customerMap.put("accountNumber", appUtil.hasColumn(rs, "account_number"));
                            customerMap.put("username", appUtil.hasColumn(rs, "username"));
                            customerMap.put("customerName", appUtil.hasColumn(rs, "customer_name"));
                            customerMap.put("fullName", appUtil.hasColumn(rs, "full_name"));
                            objMap.put("customer", (customerMap.get("customerId") != null && customerMap.get("accountNumber") != null && customerMap.get("username") != null && customerMap.get("customerName") != null && customerMap.get("fullName") != null) ? customerMap : customerUtil.getSelectionByCustomerId(headers, (UUID) customerMap.get("customerId"), false));
                            break;

                        case "finalDestinationAgent":
                            Map<String, Object> agentMap = new LinkedHashMap<>();
                            agentMap.put("agentId", appUtil.hasColumn(rs, "agent_id"));
                            agentMap.put("agentCode", appUtil.hasColumn(rs, "agent_code"));
                            agentMap.put("agentName", appUtil.hasColumn(rs, "agent_name"));
                            objMap.put("finalDestinationAgent", (agentMap.get("agentId") != null && agentMap.get("agentCode") != null && agentMap.get("agentName") != null) ? agentMap : agentUtil.getSelectionByAgentId(headers, (UUID) agentMap.get("agentId"), false));
                            break;

                        case "cargoService":
                            Map<String, Object> cargoServiceMap = new LinkedHashMap<>();
                            cargoServiceMap.put("cargoServiceId", appUtil.hasColumn(rs, "cargo_service_id"));
                            cargoServiceMap.put("cargoServiceCode", appUtil.hasColumn(rs, "cargo_service_code"));
                            cargoServiceMap.put("cargoServiceTitle", appUtil.hasColumn(rs, "cargo_service_title_lang"));
                            objMap.put("cargoService", (cargoServiceMap.get("cargoServiceId") != null && cargoServiceMap.get("cargoServiceCode") != null && cargoServiceMap.get("cargoServiceTitle") != null) ? cargoServiceMap : cargoServiceUtil.getSelectionByCargoServiceId(headers, (UUID) cargoServiceMap.get("cargoServiceId"), false));
                            break;

                        case "shippingTerm":
                            Map<String, Object> shippingTermMap = new LinkedHashMap<>();
                            shippingTermMap.put("shippingTermId", appUtil.hasColumn(rs, "shipping_term_id"));
                            shippingTermMap.put("shippingTermCode", appUtil.hasColumn(rs, "shipping_term_code"));
                            shippingTermMap.put("shippingTermTitle", appUtil.hasColumn(rs, "shipping_term_title"));
                            objMap.put("shippingTerm", (shippingTermMap.get("shippingTermId") != null && shippingTermMap.get("shippingTermCode") != null && shippingTermMap.get("shippingTermTitle") != null) ? shippingTermMap : shippingTermUtil.getSelectionByShippingTermId(headers, (UUID) shippingTermMap.get("shippingTermId"), false));

                            Map<String, Object> shippingTermStatusMap = new LinkedHashMap<>();
                            shippingTermStatusMap.put("shippingTermStatusId", appUtil.hasColumn(rs, "shipping_term_status_id"));
                            shippingTermStatusMap.put("shippingTermStatusCode", appUtil.hasColumn(rs, "shipping_term_status_code"));
                            shippingTermStatusMap.put("shippingTermStatusTitle", appUtil.hasColumn(rs, "shipping_term_status_title"));
                            objMap.put("shippingTermStatus", (shippingTermStatusMap.get("shippingTermStatusId") != null && shippingTermStatusMap.get("shippingTermStatusCode") != null && shippingTermStatusMap.get("shippingTermStatusTitle") != null) ? shippingTermStatusMap : shippingTermStatusUtil.getSelectionByShippingTermStatusId(headers, (UUID) shippingTermStatusMap.get("shippingTermStatusId"), false));
                            break;

                        case "incoterm":
                            Map<String, Object> incotermMap = new LinkedHashMap<>();
                            incotermMap.put("incotermId", appUtil.hasColumn(rs, "incoterm_id"));
                            incotermMap.put("incotermCode", appUtil.hasColumn(rs, "incoterm_code"));
                            incotermMap.put("incotermTitle", appUtil.hasColumn(rs, "incoterm_title"));
                            objMap.put("incoterm", (incotermMap.get("incotermId") != null && incotermMap.get("incotermCode") != null && incotermMap.get("incotermTitle") != null) ? incotermMap : agentUtil.getSelectionByAgentId(headers, (UUID) incotermMap.get("incotermId"), false));
                            break;

                        case "checkPoint":
                            Map<String, Object> checkPointMap = new LinkedHashMap<>();
                            checkPointMap.put("checkPointId", appUtil.hasColumn(rs, "check_point_id"));
                            checkPointMap.put("checkPointCode", appUtil.hasColumn(rs, "check_point_code"));
                            checkPointMap.put("checkPointTitle", appUtil.hasColumn(rs, "check_point_title_lang"));
                            objMap.put("checkPoint", (checkPointMap.get("checkPointId") != null && checkPointMap.get("checkPointCode") != null && checkPointMap.get("checkPointTitle") != null) ? checkPointMap : checkPointUtil.getSelectionByCheckPointId(headers, (UUID) checkPointMap.get("checkPointId"), false));
                            break;

                        case "shipper":
                            objMap.put("shipper", appUtil.hasColumn(rs, "shipper"));
                            break;

                        case "shipperLocation":
                            countryMap = new LinkedHashMap<>();
                            countryMap.put("countryId", appUtil.hasColumn(rs, "spctr_shipper_country_id"));
                            countryMap.put("countryCode", appUtil.hasColumn(rs, "spctr_shipper_country_code"));
                            countryMap.put("countryTitle", appUtil.hasColumn(rs, "spctr_shipper_country_title_lang"));
                            objMap.put("shipperCountry", (countryMap.get("countryId") != null && countryMap.get("countryCode") != null && countryMap.get("countryTitle") != null) ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));

                            provinceMap = new LinkedHashMap<>();
                            provinceMap.put("provinceId", appUtil.hasColumn(rs, "spprv_shipper_province_id"));
                            provinceMap.put("provinceCode", appUtil.hasColumn(rs, "spprv_shipper_province_code"));
                            provinceMap.put("provinceTitle", appUtil.hasColumn(rs, "spprv_shipper_province_title_lang"));
                            objMap.put("shipperProvince", (provinceMap.get("provinceId") != null && provinceMap.get("provinceCode") != null && provinceMap.get("provinceTitle") != null) ? provinceMap : provinceUtil.getSelectionByProvinceId(headers, (UUID) provinceMap.get("provinceId"), false));

                            districtMap = new LinkedHashMap<>();
                            districtMap.put("districtId", appUtil.hasColumn(rs, "spdst_shipper_district_id"));
                            districtMap.put("districtCode", appUtil.hasColumn(rs, "spdst_shipper_district_code"));
                            districtMap.put("districtTitle", appUtil.hasColumn(rs, "spdst_shipper_district_title_lang"));
                            objMap.put("shipperDistrict", (districtMap.get("districtId") != null && districtMap.get("districtCode") != null && districtMap.get("districtTitle") != null) ? districtMap : districtUtil.getSelectionByDistrictId(headers, (UUID) districtMap.get("districtId"), false));

                            communeMap = new LinkedHashMap<>();
                            communeMap.put("communeId", appUtil.hasColumn(rs, "spcom_shipper_commune_id"));
                            communeMap.put("communeCode", appUtil.hasColumn(rs, "spcom_shipper_commune_code"));
                            communeMap.put("communeTitle", appUtil.hasColumn(rs, "spcom_shipper_commune_title_lang"));
                            objMap.put("shipperCommune", (communeMap.get("communeId") != null && communeMap.get("communeCode") != null && communeMap.get("communeTitle") != null) ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));

                            villageMap = new LinkedHashMap<>();
                            villageMap.put("villageId", appUtil.hasColumn(rs, "spvlg_shipper_village_id"));
                            villageMap.put("villageCode", appUtil.hasColumn(rs, "spvlg_shipper_village_code"));
                            villageMap.put("villageTitle", appUtil.hasColumn(rs, "spvlg_shipper_village_title_lang"));
                            objMap.put("shipperVillage", (villageMap.get("villageId") != null && villageMap.get("villageCode") != null && villageMap.get("villageTitle") != null) ? villageMap : villageUtil.getSelectionByVillageId(headers, (UUID) villageMap.get("villageId"), false));
                            break;

                        case "consignee":
                            objMap.put("consignee", appUtil.hasColumn(rs, "consignee"));
                            break;

                        case "consigneeLocation":
                            countryMap = new LinkedHashMap<>();
                            countryMap.put("countryId", appUtil.hasColumn(rs, "cnctr_consignee_country_id"));
                            countryMap.put("countryCode", appUtil.hasColumn(rs, "cnctr_consignee_country_code"));
                            countryMap.put("countryTitle", appUtil.hasColumn(rs, "cnctr_consignee_country_title_lang"));
                            objMap.put("consigneeCountry", (countryMap.get("countryId") != null && countryMap.get("countryCode") != null && countryMap.get("countryTitle") != null) ? countryMap : countryUtil.getSelectionByCountryId(headers, (UUID) countryMap.get("countryId"), false));

                            provinceMap = new LinkedHashMap<>();
                            provinceMap.put("provinceId", appUtil.hasColumn(rs, "cnprv_consignee_province_id"));
                            provinceMap.put("provinceCode", appUtil.hasColumn(rs, "cnprv_consignee_province_code"));
                            provinceMap.put("provinceTitle", appUtil.hasColumn(rs, "cnprv_consignee_province_title_lang"));
                            objMap.put("consigneeProvince", (provinceMap.get("provinceId") != null && provinceMap.get("provinceCode") != null && provinceMap.get("provinceTitle") != null) ? provinceMap : provinceUtil.getSelectionByProvinceId(headers, (UUID) provinceMap.get("provinceId"), false));

                            districtMap = new LinkedHashMap<>();
                            districtMap.put("districtId", appUtil.hasColumn(rs, "cndst_consignee_district_id"));
                            districtMap.put("districtCode", appUtil.hasColumn(rs, "cndst_consignee_district_code"));
                            districtMap.put("districtTitle", appUtil.hasColumn(rs, "cndst_consignee_district_title_lang"));
                            objMap.put("consigneeDistrict", (districtMap.get("districtId") != null && districtMap.get("districtCode") != null && districtMap.get("districtTitle") != null) ? districtMap : districtUtil.getSelectionByDistrictId(headers, (UUID) districtMap.get("districtId"), false));

                            communeMap = new LinkedHashMap<>();
                            communeMap.put("communeId", appUtil.hasColumn(rs, "cncom_consignee_commune_id"));
                            communeMap.put("communeCode", appUtil.hasColumn(rs, "cncom_consignee_commune_code"));
                            communeMap.put("communeTitle", appUtil.hasColumn(rs, "cncom_consignee_commune_title_lang"));
                            objMap.put("consigneeCommune", (communeMap.get("communeId") != null && communeMap.get("communeCode") != null && communeMap.get("communeTitle") != null) ? communeMap : communeUtil.getSelectionByCommuneId(headers, (UUID) communeMap.get("communeId"), false));

                            villageMap = new LinkedHashMap<>();
                            villageMap.put("villageId", appUtil.hasColumn(rs, "cnvlg_consignee_village_id"));
                            villageMap.put("villageCode", appUtil.hasColumn(rs, "cnvlg_consignee_village_code"));
                            villageMap.put("villageTitle", appUtil.hasColumn(rs, "cnvlg_consignee_village_title_lang"));
                            objMap.put("consigneeVillage", (villageMap.get("villageId") != null && villageMap.get("villageCode") != null && villageMap.get("villageTitle") != null) ? villageMap : villageUtil.getSelectionByVillageId(headers, (UUID) villageMap.get("villageId"), false));
                            break;

                        case "activeStatus":
                            objMap.put("activeStatus", appUtil.hasColumn(rs, "active_status"));
                            break;

                        case "enableStatus":
                            objMap.put("enableStatus", appUtil.hasColumn(rs, "enable_status"));
                            break;

                        case "createdInfo":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cag_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cag_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cag_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cag_created_at")));

                            break;

                        case "updatedInfo":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cag_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cag_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cag_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cag_updated_at")));
                            break;

                        case "createdBy":
                            createdByMap = new LinkedHashMap<>();
                            createdByMap.put("userAuthId", appUtil.hasColumn(rs, "cag_created_by"));
                            createdByMap.put("username", appUtil.hasColumn(rs, "cag_created_by_username"));
                            createdByMap.put("fullName", appUtil.hasColumn(rs, "cag_created_by_full_name"));

                            objMap.put("createdBy", (createdByMap.get("userAuthId") != null && createdByMap.get("username") != null && createdByMap.get("fullName") != null) ? createdByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) createdByMap.get("userAuthId"), false));
                            break;

                        case "createdAt":
                            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cag_created_at")));
                            break;

                        case "updatedBy":
                            updatedByMap = new LinkedHashMap<>();
                            updatedByMap.put("userAuthId", appUtil.hasColumn(rs, "cag_updated_by"));
                            updatedByMap.put("username", appUtil.hasColumn(rs, "cag_updated_by_username"));
                            updatedByMap.put("fullName", appUtil.hasColumn(rs, "cag_updated_by_full_name"));

                            objMap.put("updatedBy", (updatedByMap.get("userAuthId") != null && updatedByMap.get("username") != null && updatedByMap.get("fullName") != null) ? updatedByMap : userAuthUtil.getSelectionByUserAuthId(headers, (UUID) updatedByMap.get("userAuthId"), false));
                            break;

                        case "updatedAt":
                            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs, "cag_updated_at")));
                            break;

                        default:
                            break;

                    }
                }
            }

            return objMap;
        };
    }


    private SQL listingSqlBuilder(Headers headers, Map<String, Object> filter, List<String> fields){

        List<String> aliasTables = new ArrayList<>(sqlUtil.aliasTableGenerate(fields));

        String search = (String) filter.get("search");

        List<String> mblNumbers = (List<String>) filter.get("mblNumbers");
        List<String> hblNumbers = (List<String>) filter.get("hblNumbers");
        List<String> jobNumbers = (List<String>) filter.get("jobNumbers");
        List<UUID> customerIds = (List<UUID>) filter.get("customerIds");
        List<UUID> finalDestinationAgentIds = (List<UUID>) filter.get("finalDestinationAgentIds");
        List<UUID> cargoServiceIds = (List<UUID>) filter.get("cargoServiceIds");

        LocalDateTime createdFromAt = (LocalDateTime) filter.get("createdFromAt");
        LocalDateTime createdToAt = (LocalDateTime) filter.get("createdToAt");

        SQL sql = new SQL();

        sql.FROM("cargo as cag");

        if (aliasTables.contains("cagcrb")){

            sql.LEFT_OUTER_JOIN("user_auth as cagcrb on cagcrb.user_auth_id = cag.created_by");

        }

        if (aliasTables.contains("cagupb")){

            sql.LEFT_OUTER_JOIN("user_auth as cagupb on cagupb.user_auth_id = cag.updated_by");

        }

        if(aliasTables.contains("csm")){

            sql.LEFT_OUTER_JOIN("customer as csm on csm.customer_id = cag.customer_id");
        }

        if(aliasTables.contains("agn")){

            sql.LEFT_OUTER_JOIN("agent as agn on agn.agent_id = cag.final_destination_agent_id");
        }

        if (aliasTables.contains("cgs")){
            sql.LEFT_OUTER_JOIN("cargo_service as cgs on cgs.cargo_service_id = cag.cargo_service_id");
            sql.LEFT_OUTER_JOIN("cargo_service_title as cgst on cgst.cargo_service_id = cgs.cargo_service_id and cgst.lang = '"+ headers.getLanguage() +"' and cgst.enable_status = 1 and cgst.deleted_status = 0");
        }

        if (aliasTables.contains("shptm")) {
            sql.LEFT_OUTER_JOIN("shipping_term as shptm on shptm.shipping_term_id = cag.shipping_term_id");
        }

        if (aliasTables.contains("sts")) {
            sql.LEFT_OUTER_JOIN("shipping_term_status as sts on sts.shipping_term_status_id = cag.shipping_term_status_id");
        }

        if (aliasTables.contains("ico")) {
            sql.LEFT_OUTER_JOIN("incoterm as ico on ico.incoterm_id = cag.incoterm_id");
        }

        if (aliasTables.contains("chp")){
            sql.LEFT_OUTER_JOIN("cargo_check_point as cacp on cacp.cargo_check_point_id = cag.last_cargo_check_point_id");
            sql.LEFT_OUTER_JOIN("check_point as chp on chp.check_point_id = cacp.check_point_id");
            sql.LEFT_OUTER_JOIN("check_point_title as chpt on chpt.check_point_id = chp.check_point_id and chpt.lang = '"+ headers.getLanguage() +"' and chpt.enable_status = 1 and chpt.deleted_status = 0");
        }

        // SHIPPER LOCATION
        if(aliasTables.contains("spctr")){

            sql.LEFT_OUTER_JOIN("country as spctr on spctr.country_id = cag.shipper_country_id");
            sql.LEFT_OUTER_JOIN("country_title as spctrt on spctrt.country_id = spctr.country_id and spctrt.lang = '"+ headers.getLanguage() +"' and spctrt.enable_status = 1 and spctrt.deleted_status = 0");
        }
        if(aliasTables.contains("spprv")){

            sql.LEFT_OUTER_JOIN("province as spprv on spprv.province_id = cag.shipper_province_id");
            sql.LEFT_OUTER_JOIN("province_title as spprvt on spprvt.province_id = spprv.province_id and spprvt.lang = '"+ headers.getLanguage() +"' and spprvt.enable_status = 1 and spprvt.deleted_status = 0");
        }
        if(aliasTables.contains("spdst")){

            sql.LEFT_OUTER_JOIN("district as spdst on spdst.district_id = cag.shipper_district_id");
            sql.LEFT_OUTER_JOIN("district_title as spdstt on spdstt.district_id = spdst.district_id and spdstt.lang = '"+ headers.getLanguage() +"' and spdstt.enable_status = 1 and spdstt.deleted_status = 0");
        }
        if(aliasTables.contains("spcom")){

            sql.LEFT_OUTER_JOIN("commune as spcom on spcom.commune_id = cag.shipper_commune_id");
            sql.LEFT_OUTER_JOIN("commune_title as spcomt on spcomt.commune_id = spcom.commune_id and spcomt.lang = '"+ headers.getLanguage() +"' and spcomt.enable_status = 1 and spcomt.deleted_status = 0");
        }
        if(aliasTables.contains("spvlg")){

            sql.LEFT_OUTER_JOIN("village as spvlg on spvlg.village_id = cag.shipper_village_id");
            sql.LEFT_OUTER_JOIN("village_title as spvlgt on spvlgt.village_id = spvlg.village_id and spvlgt.lang = '"+ headers.getLanguage() +"' and spvlgt.enable_status = 1 and spvlgt.deleted_status = 0");
        }

        // CONSIGNEE LOCATION
        if(aliasTables.contains("cnctr")){

            sql.LEFT_OUTER_JOIN("country as cnctr on cnctr.country_id = cag.consignee_country_id");
            sql.LEFT_OUTER_JOIN("country_title as cnctrt on cnctrt.country_id = cnctr.country_id and cnctrt.lang = '"+ headers.getLanguage() +"' and cnctrt.enable_status = 1 and cnctrt.deleted_status = 0");
        }
        if(aliasTables.contains("cnprv")){

            sql.LEFT_OUTER_JOIN("province as cnprv on cnprv.province_id = cag.consignee_province_id");
            sql.LEFT_OUTER_JOIN("province_title as cnprvt on cnprvt.province_id = cnprv.province_id and cnprvt.lang = '"+ headers.getLanguage() +"' and cnprvt.enable_status = 1 and cnprvt.deleted_status = 0");
        }
        if(aliasTables.contains("cndst")){

            sql.LEFT_OUTER_JOIN("district as cndst on cndst.district_id = cag.consignee_district_id");
            sql.LEFT_OUTER_JOIN("district_title as cndstt on cndstt.district_id = cndst.district_id and cndstt.lang = '"+ headers.getLanguage() +"' and cndstt.enable_status = 1 and cndstt.deleted_status = 0");
        }
        if(aliasTables.contains("cncom")){

            sql.LEFT_OUTER_JOIN("commune as cncom on cncom.commune_id = cag.consignee_commune_id");
            sql.LEFT_OUTER_JOIN("commune_title as cncomt on cncomt.commune_id = cncom.commune_id and cncomt.lang = '"+ headers.getLanguage() +"' and cncomt.enable_status = 1 and cncomt.deleted_status = 0");
        }
        if(aliasTables.contains("cnvlg")){

            sql.LEFT_OUTER_JOIN("village as cnvlg on cnvlg.village_id = cag.consignee_village_id");
            sql.LEFT_OUTER_JOIN("village_title as cnvlgt on cnvlgt.village_id = cnvlg.village_id and cnvlgt.lang = '"+ headers.getLanguage() +"' and cnvlgt.enable_status = 1 and cnvlgt.deleted_status = 0");
        }

        // WHERE
        sql.WHERE("cag.deleted_status = 0");

        if (mblNumbers != null && !mblNumbers.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, mblNumbers);
            sql.AND();
            sql.WHERE("lower(cag.mbl_number)" + strCondition);
        }

        if (hblNumbers != null && !hblNumbers.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, hblNumbers);
            sql.AND();
            sql.WHERE("lower(cag.hbl_number)" + strCondition);
        }

        if (jobNumbers != null && !jobNumbers.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueString(headers, jobNumbers);
            sql.AND();
            sql.WHERE("lower(cag.job_number)" + strCondition);
        }

        if (customerIds != null && !customerIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, customerIds, 1);
            sql.AND();
            sql.WHERE("cag.customer_id"  + strCondition);
        }

        if (finalDestinationAgentIds != null && !finalDestinationAgentIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, finalDestinationAgentIds, 1);
            sql.AND();
            sql.WHERE("cag.final_destination_agent_id"  + strCondition);
        }

        if (cargoServiceIds != null && !cargoServiceIds.isEmpty()){

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, cargoServiceIds, 1);
            sql.AND();
            sql.WHERE("cag.cargo_service_id"  + strCondition);
        }

        if (createdFromAt != null) {

            sql.AND();
            sql.WHERE("cag.created_at >= '" + appUtil.localDateTimeToUTC(headers.getTimezone(), createdFromAt) + "'");

        }

        if (createdToAt != null) {

            sql.AND();
            sql.WHERE("cag.created_at <= '" + appUtil.localDateTimeToUTC(headers.getTimezone(), createdToAt)  + "'");

        }

        // Global Search ( Only Primary Table and Indexer )
        if (Strings.isNotBlank(search)) {

        }

        return sql;
    }

    private SQL listingSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount) {

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
         sql = !isCount ? sqlUtil.orderBy(sql, sorting, "cag.id") : sql;

        // PAGINATE
        if(!isCount) {

            int pageNum = (int) filter.get("pageNum");
            int pageSize = (int) filter.get("pageSize");

            if (pageSize > 0) {

                sql.LIMIT(pageSize);
                sql.OFFSET((long) (pageNum - 1) * pageSize);
            }
        }

        return sql;
    }

    private SQL listingExportSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting){

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = sqlUtil.groupBy(sql);

        // SORTING (SAMPLE)
        // sql = sqlUtil.orderBy(sql, sorting, "id");

        return sql;
    }

    private SQL listingExportSqlStatement(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, boolean isCount){

        // FIELDS
        List<String> queryFields = new ArrayList<>(fields);

        // BUILDER
        SQL sql = listingSqlBuilder(headers,filter, fields);

        // SELECT
        sql.SELECT(String.join(",", queryFields));

        // GROUP BY
        sql = !isCount ? sqlUtil.groupBy(sql) : sql;

        // SORTING (SAMPLE)
        // sql = !isCount ? sqlUtil.orderBy(sql, sorting, "id") : sql;

        return sql;
    }

    @Override
    public Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, true).toString();
        return sqlUtil.recordCountAble(sql);
    }

    @Override
    public List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingSqlStatement(headers, filter, fields, sorting, false).toString();
        return jdbcTemplate.query(sql, listMapper(headers, fields));
    }

    @Override
    public List<Map<String, Object>> getCustomerBillList(Headers headers, Map<String, Object> filter) {

        UUID cargoId = (UUID) filter.get("cargoId");
        List<UUID> cargoRouteIds = (List<UUID>) filter.get("cargoRouteIds");

        SQL sql = new SQL();

        sql.FROM("cargo as cag");

        sql.LEFT_OUTER_JOIN("cargo_route as crt on crt.cargo_id = cag.cargo_id and crt.enable_status = 1 and crt.deleted_status = 0");

        sql.WHERE("cag.enable_status = 1", "cag.deleted_status = 0");

        if (cargoId != null) {

            sql.AND();
            sql.WHERE("cag.cargo_id = " + appUtil.uuidToStringWithQuote(cargoId));
        }

        if (cargoRouteIds != null && !cargoRouteIds.isEmpty()) {

            String strCondition = sqlUtil.setQueryConditionUniqueUUID(headers, cargoRouteIds, 1);
            sql.AND();
            sql.WHERE("crt.cargo_route_id"  + strCondition);
        }

        sql.SELECT("cag.cargo_id");
        sql.SELECT("cag.cargo_tracking_number");
        sql.SELECT("cag.job_number");
        sql.SELECT("cag.mbl_number");
        sql.SELECT("cag.hbl_number");
        sql.SELECT("cag.customer_id");
        sql.SELECT("cag.cargo_service_id");
        sql.SELECT("cag.shipping_term_status_id");
        sql.SELECT("cag.incoterm_id");
        sql.SELECT("cag.shipper");
        sql.SELECT("cag.shipper_country_id");
        sql.SELECT("cag.shipper_province_id");
        sql.SELECT("cag.shipper_district_id");
        sql.SELECT("cag.shipper_commune_id");
        sql.SELECT("cag.shipper_village_id");

        sql.SELECT("cag.consignee");
        sql.SELECT("cag.consignee_country_id");
        sql.SELECT("cag.consignee_province_id");
        sql.SELECT("cag.consignee_district_id");
        sql.SELECT("cag.consignee_commune_id");
        sql.SELECT("cag.consignee_village_id");
        sql.SELECT("cag.origin_departure_at");

        sql.SELECT("cag.notify_party");

        sql.SELECT("crt.cargo_route_id");
        sql.SELECT("crt.mbl_number as route_mbl_number");
        sql.SELECT("crt.hbl_number as route_hbl_number");
        sql.SELECT("crt.agent_id");
        sql.SELECT("crt.carrier_name");
        sql.SELECT("crt.voyage_number");
        sql.SELECT("crt.shipping_method_id");
        sql.SELECT("crt.origin_country_id");
        sql.SELECT("crt.origin_province_id");
        sql.SELECT("crt.origin_district_id");
        sql.SELECT("crt.origin_commune_id");
        sql.SELECT("crt.origin_village_id");
        sql.SELECT("crt.etd_at");
        sql.SELECT("crt.destination_country_id");
        sql.SELECT("crt.destination_province_id");
        sql.SELECT("crt.destination_district_id");
        sql.SELECT("crt.destination_commune_id");
        sql.SELECT("crt.destination_village_id");
        sql.SELECT("crt.eta_at");
        sql.SELECT("crt.order_level");

        sql.SELECT("cag.place_of_receipt_country_id");
        sql.SELECT("cag.place_of_receipt_province_id");
        sql.SELECT("cag.place_of_receipt_district_id");
        sql.SELECT("cag.place_of_receipt_commune_id");
        sql.SELECT("cag.place_of_receipt_village_id");

        sql.SELECT("cag.loading_site_id");
        sql.SELECT("cag.discharge_site_id");

        sql.SELECT("cag.place_of_delivery_country_id");
        sql.SELECT("cag.place_of_delivery_province_id");
        sql.SELECT("cag.place_of_delivery_district_id");
        sql.SELECT("cag.place_of_delivery_commune_id");
        sql.SELECT("cag.place_of_delivery_village_id");

        sql.SELECT("cag.pre_carriage_by");
        sql.SELECT("cag.uom_id");
        sql.SELECT("cag.total_package_amount");
        sql.SELECT("cag.total_piece_amount");
        sql.SELECT("cag.total_weight");
        sql.SELECT("cag.total_cbm");

        sql.SELECT("cag.freight_currency_id");
        sql.SELECT("cag.company_payment_method_id");
        sql.SELECT("cag.chargeable_option_id");
        sql.SELECT("cag.issued_bill_status");
        sql.SELECT("cag.issued_bill_branch_id");
        sql.SELECT("cag.issued_bill_at");
        sql.SELECT("cag.shipping_mark");
        sql.SELECT("cag.cargo_remark");
        sql.SELECT("cag.description");

        sql.SELECT("cag.created_by");
        sql.SELECT("cag.created_at");
        sql.SELECT("cag.updated_by");
        sql.SELECT("cag.updated_at");

        sql.ORDER_BY("crt.order_level asc");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("cargoId", appUtil.hasColumn(rs, "cargo_id"));
            objMap.put("cargoTrackingNumber", appUtil.hasColumn(rs, "cargo_tracking_number"));
            objMap.put("jobNumber", appUtil.hasColumn(rs, "job_number"));
            objMap.put("mblNumber", appUtil.hasColumn(rs, "mbl_number"));
            objMap.put("hblNumber", appUtil.hasColumn(rs, "hbl_number"));

            objMap.put("customer", customerUtil.getSelectionByCustomerId(headers, (UUID) appUtil.hasColumn(rs, "customer_id"), false));
            objMap.put("cargoService", cargoServiceUtil.getSelectionByCargoServiceId(headers, (UUID) appUtil.hasColumn(rs, "cargo_service_id"), false));

            objMap.put("shippingTermStatus", shippingTermStatusUtil.getSelectionByShippingTermStatusId(headers, (UUID) appUtil.hasColumn(rs, "shipping_term_status_id"), false));

            objMap.put("shipper", appUtil.hasColumn(rs, "shipper"));
            objMap.put("shipperCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "shipper_country_id"), false));
            objMap.put("shipperProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "shipper_province_id"), false));
            objMap.put("shipperDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "shipper_district_id"), false));
            objMap.put("shipperCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "shipper_commune_id"), false));
            objMap.put("shipperVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "shipper_village_id"), false));

            objMap.put("consignee", appUtil.hasColumn(rs, "consignee"));
            objMap.put("consigneeCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "consignee_country_id"), false));
            objMap.put("consigneeProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "consignee_province_id"), false));
            objMap.put("consigneeDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "consignee_district_id"), false));
            objMap.put("consigneeCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "consignee_commune_id"), false));
            objMap.put("consigneeVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "consignee_village_id"), false));

            objMap.put("notifyParty", appUtil.hasColumn(rs, "notify_party"));

            objMap.put("placeOfReceiptCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_country_id"), false));
            objMap.put("placeOfReceiptProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_province_id"), false));
            objMap.put("placeOfReceiptDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_district_id"), false));
            objMap.put("placeOfReceiptCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_commune_id"), false));
            objMap.put("placeOfReceiptVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_village_id"), false));

            objMap.put("loadingSite", siteUtil.getSelectionWithLocationBySiteId(headers, (UUID) appUtil.hasColumn(rs, "loading_site_id"), false));
            objMap.put("dischargeSite", siteUtil.getSelectionWithLocationBySiteId(headers, (UUID) appUtil.hasColumn(rs, "discharge_site_id"), false));

            objMap.put("placeOfDeliverCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_country_id"), false));
            objMap.put("placeOfDeliverProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_province_id"), false));
            objMap.put("placeOfDeliverDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_district_id"), false));
            objMap.put("placeOfDeliverCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_commune_id"), false));
            objMap.put("placeOfDeliverVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_village_id"), false));

            objMap.put("preCarriageBy", appUtil.hasColumn(rs, "pre_carriage_by"));
            objMap.put("uom", uomUtil.getSelectionByUomId(headers, (UUID) appUtil.hasColumn(rs, "uom_id"), false));
            objMap.put("totalPackageAmount", appUtil.hasColumn(rs, "total_package_amount"));
            objMap.put("totalPieceAmount", appUtil.hasColumn(rs, "total_piece_amount"));
            objMap.put("totalWeight", appUtil.hasColumn(rs, "total_weight"));
            objMap.put("totalCbm", appUtil.roundNumber((Double) appUtil.hasColumn(rs, "total_cbm"), 3));

            objMap.put("freightCurrency", currencyUtil.getSelectionByCurrencyId(headers, (UUID) appUtil.hasColumn(rs, "freight_currency_id"), false));
            objMap.put("companyPaymentMethod", companyPaymentMethodUtil.getSelectionByCompanyPaymentMethodId(headers, (UUID) appUtil.hasColumn(rs, "company_payment_method_id"), false));
            objMap.put("chargeableOption", chargeableOptionUtil.getSelectionByChargeableOptionId(headers, (UUID) appUtil.hasColumn(rs, "chargeable_option_id"), false));

            objMap.put("issuedBillStatus", appUtil.hasColumn(rs, "issued_bill_status"));
            objMap.put("issuedBillBranch", branchUtil.getSelectionWithLocationByBranchId(headers, (UUID) appUtil.hasColumn(rs, "issued_bill_branch_id"), false));
            objMap.put("issuedBillAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"issued_bill_at")));

            objMap.put("shippingMark", appUtil.hasColumn(rs, "shipping_mark"));
            objMap.put("cargoRemark", appUtil.hasColumn(rs, "cargo_remark"));
            objMap.put("description", appUtil.hasColumn(rs, "description"));

            objMap.put("cargoContainers", cargoContainerUtil.getListByCargoId(headers, (UUID) appUtil.hasColumn(rs, "cargo_id")));

            objMap.put("firstOriginDepartureAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"origin_departure_at")));

            Map<String, Object> cargoRouteMap = new LinkedHashMap<>();
            cargoRouteMap.put("cargoRouteId", appUtil.hasColumn(rs, "cargo_route_id"));
            cargoRouteMap.put("mblNumber", appUtil.hasColumn(rs, "route_mbl_number"));
            cargoRouteMap.put("hblNumber", appUtil.hasColumn(rs, "route_hbl_number"));
            cargoRouteMap.put("agent", agentUtil.getByAgentId(headers, (UUID) appUtil.hasColumn(rs, "agent_id"), false));
            cargoRouteMap.put("shippingMethod", shippingMethodUtil.getSelectionByShippingMethodId(headers, (UUID) appUtil.hasColumn(rs, "shipping_method_id"), false));
            cargoRouteMap.put("carrierName", appUtil.hasColumn(rs, "carrier_name"));
            cargoRouteMap.put("voyageNumber", appUtil.hasColumn(rs, "voyage_number"));
            cargoRouteMap.put("originCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "origin_country_id"), false));
            cargoRouteMap.put("originProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "origin_province_id"), false));
            cargoRouteMap.put("originDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "origin_district_id"), false));
            cargoRouteMap.put("originCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "origin_commune_id"), false));
            cargoRouteMap.put("originVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "origin_village_id"), false));
            cargoRouteMap.put("etdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"etd_at")));
            cargoRouteMap.put("destinationCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "destination_country_id"), false));
            cargoRouteMap.put("destinationProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "destination_province_id"), false));
            cargoRouteMap.put("destinationDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "destination_district_id"), false));
            cargoRouteMap.put("destinationCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "destination_commune_id"), false));
            cargoRouteMap.put("destinationVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "destination_village_id"), false));
            cargoRouteMap.put("etaAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"eta_at")));
            cargoRouteMap.put("orderLevel", appUtil.hasColumn(rs, "order_level"));
            objMap.put("cargoRoute", cargoRouteMap);

            // created info
            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"created_at")));

            // updated info
            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"updated_at")));

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);


    }

    @Override
    public List<Map<String, Object>> export(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        String sql = listingExportSqlStatement(headers, filter, fields, sorting).toString();
        return jdbcTemplate.queryForList(sql);
    }

    public List<Map<String, Object>> listingExporting(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, Integer exportFileStatus){

        String sql = listingExportSqlStatement(headers, filter, fields, sorting, false).toString();
        List<Map<String, Object>> dataSet = jdbcTemplate.query(sql, listMapper(headers, fields));

        switch (exportFileStatus){

            case 1: // CSV File

                break;
            case 2: // Excel (2017)

                break;
            case 3: // PDF

                break;
            default: // NOTHING

                break;
        }

        return dataSet;
    }


    @Override
    public Map<String, Object> getDetailByCargoId(Headers headers, UUID cargoId) {

        SQL sql = new SQL();

        sql.FROM("cargo as cag");

        sql.WHERE("cag.cargo_id = " + appUtil.uuidToStringWithQuote(cargoId));

        sql.AND();
        sql.WHERE("cag.deleted_status = 0");

        sql.SELECT("*");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("cargoId", appUtil.hasColumn(rs, "cargo_id"));
            objMap.put("cargoTrackingNumber", appUtil.hasColumn(rs, "cargo_tracking_number"));
            objMap.put("mblNumber", appUtil.hasColumn(rs, "mbl_number"));
            objMap.put("hblNumber", appUtil.hasColumn(rs, "hbl_number"));
            objMap.put("jobNumber", appUtil.hasColumn(rs, "job_number"));

            objMap.put("customer", customerUtil.getByCustomerId(headers, (UUID) appUtil.hasColumn(rs, "customer_id"), false));
            objMap.put("finalDestinationAgent", agentUtil.getSelectionByAgentId(headers, (UUID) appUtil.hasColumn(rs, "final_destination_agent_id"), false));
            objMap.put("cargoService", cargoServiceUtil.getSelectionByCargoServiceId(headers, (UUID) appUtil.hasColumn(rs, "cargo_service_id"), false));

            objMap.put("shippingTermStatus", shippingTermStatusUtil.getSelectionByShippingTermStatusId(headers, (UUID) appUtil.hasColumn(rs, "shipping_term_status_id"), false));

            objMap.put("incoterm", incotermUtil.getSelectionByIncotermId(headers, (UUID) appUtil.hasColumn(rs, "incoterm_id"), false));

            objMap.put("shipper", appUtil.hasColumn(rs, "shipper"));
            objMap.put("shipperCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "shipper_country_id"), false));
            objMap.put("shipperProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "shipper_province_id"), false));
            objMap.put("shipperDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "shipper_district_id"), false));
            objMap.put("shipperCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "shipper_commune_id"), false));
            objMap.put("shipperVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "shipper_village_id"), false));

            objMap.put("consignee", appUtil.hasColumn(rs, "consignee"));
            objMap.put("consigneeCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "consignee_country_id"), false));
            objMap.put("consigneeProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "consignee_province_id"), false));
            objMap.put("consigneeDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "consignee_district_id"), false));
            objMap.put("consigneeCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "consignee_commune_id"), false));
            objMap.put("consigneeVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "consignee_village_id"), false));

            objMap.put("notifyParty", appUtil.hasColumn(rs, "notify_party"));

            objMap.put("placeOfReceiptCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_country_id"), false));
            objMap.put("placeOfReceiptProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_province_id"), false));
            objMap.put("placeOfReceiptDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_district_id"), false));
            objMap.put("placeOfReceiptCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_commune_id"), false));
            objMap.put("placeOfReceiptVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "place_of_receipt_village_id"), false));

            objMap.put("loadingSite", siteUtil.getSelectionWithLocationBySiteId(headers, (UUID) appUtil.hasColumn(rs, "loading_site_id"), false));
            objMap.put("dischargeSite", siteUtil.getSelectionWithLocationBySiteId(headers, (UUID) appUtil.hasColumn(rs, "discharge_site_id"), false));

            objMap.put("placeOfDeliverCountry", countryUtil.getSelectionByCountryId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_country_id"), false));
            objMap.put("placeOfDeliverProvince", provinceUtil.getSelectionByProvinceId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_province_id"), false));
            objMap.put("placeOfDeliverDistrict", districtUtil.getSelectionByDistrictId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_district_id"), false));
            objMap.put("placeOfDeliverCommune", communeUtil.getSelectionByCommuneId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_commune_id"), false));
            objMap.put("placeOfDeliverVillage", villageUtil.getSelectionByVillageId(headers, (UUID) appUtil.hasColumn(rs, "place_of_delivery_village_id"), false));

            objMap.put("preCarriageBy", appUtil.hasColumn(rs, "pre_carriage_by"));
            objMap.put("uom", uomUtil.getSelectionByUomId(headers, (UUID) appUtil.hasColumn(rs, "uom_id"), false));

            objMap.put("freightCurrency", currencyUtil.getSelectionByCurrencyId(headers, (UUID) appUtil.hasColumn(rs, "freight_currency_id"), false));
            objMap.put("companyPaymentMethod", companyPaymentMethodUtil.getSelectionByCompanyPaymentMethodId(headers, (UUID) appUtil.hasColumn(rs, "company_payment_method_id"), false));
            objMap.put("chargeableOption", chargeableOptionUtil.getSelectionByChargeableOptionId(headers, (UUID) appUtil.hasColumn(rs, "chargeable_option_id"), false));
            objMap.put("issuedBillStatus", appUtil.hasColumn(rs, "issued_bill_status"));
            objMap.put("shippingMark", appUtil.hasColumn(rs, "shipping_mark"));
            objMap.put("cargoRemark", appUtil.hasColumn(rs, "cargo_remark"));
            objMap.put("description", appUtil.hasColumn(rs, "description"));

            objMap.put("cargoContainers", cargoContainerUtil.getListByCargoId(headers, (UUID) appUtil.hasColumn(rs, "cargo_id")));
            objMap.put("cargoRoutes", cargoRouteUtil.getListByCargoId(headers, (UUID) appUtil.hasColumn(rs, "cargo_id")));

            // created info
            objMap.put("createdBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"created_by"), false));
            objMap.put("createdAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"created_at")));

            // updated info
            objMap.put("updatedBy", userAuthUtil.getSelectionByUserAuthId(headers, (UUID) appUtil.hasColumn(rs,"updated_by"), false));
            objMap.put("updatedAt", appUtil.utcToLocalDateTime(headers.getTimezone(), appUtil.hasColumn(rs,"updated_at")));


            return objMap;
        };

        try {

            return jdbcTemplate.queryForObject(sql.toString(), mapper);

        } catch (Exception e) {

            return null;

        }
    }
}

