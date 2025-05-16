package com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.util;

import com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.cargoCheckPoint.repository.CargoCheckPointRepository;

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
public class CargoCheckPointUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CargoCheckPointRepository cargoCheckPointRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CargoCheckPointMapStruct cargoCheckPointMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCargoCheckPointRepository(CargoCheckPointRepository cargoCheckPointRepository) {
        this.cargoCheckPointRepository = cargoCheckPointRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCargoCheckPointMapStruct(CargoCheckPointMapStruct cargoCheckPointMapStruct) {
        this.cargoCheckPointMapStruct = cargoCheckPointMapStruct;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cacp.cargo_check_point_id");
        fields.add("cacp.contact_person");
        fields.add("cacp.contact_phone");

        return fields;
    }
    private List<String> listingAllFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CargoCheckPointFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
    //    filter.put("companyIds", filterDto != null && filterDto.companyIds() != null ? filterDto.companyIds() : new ArrayList<>());
        filter.put("cargoIds", filterDto != null ? filterDto.cargoIds() : null);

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
                        case "remarkDescription":
                            fields.add("cacp.remark_description");
                        break;

                        case "checkPoint":
                            fields.add("chp.check_point_id");
                            fields.add("chp.check_point_code");
                            fields.add("COALESCE(chpt.check_point_title, chp.check_point_title) as check_point_title_lang");
                            break;

                        case "branch":
                            fields.add("brn.branch_id");
                            fields.add("brn.branch_code");
                            fields.add("COALESCE(brnt.branch_title, brn.branch_title) as branch_title_lang");
                            fields.add("brn.timezone");
                            break;

                        case "site":
                            fields.add("sit.site_id");
                            fields.add("sit.site_code");
                            fields.add("COALESCE(sitt.site_title, sit.site_title) as site_title_lang");
                            break;

                        case "location":
                            fields.add("ctr.country_id");
                            fields.add("ctr.country_code");
                            fields.add("COALESCE(ctrt.country_title, ctr.country_title) as country_title_lang");

                            fields.add("prv.province_id");
                            fields.add("prv.province_code");
                            fields.add("COALESCE(prvt.province_title, prv.province_title) as province_title_lang");

                            fields.add("dst.district_id");
                            fields.add("dst.district_code");
                            fields.add("COALESCE(dstt.district_title, dst.district_title) as district_title_lang");

                            fields.add("com.commune_id");
                            fields.add("com.commune_code");
                            fields.add("COALESCE(comt.commune_title, com.commune_title) as commune_title_lang");

                            fields.add("vlg.village_id");
                            fields.add("vlg.village_code");
                            fields.add("COALESCE(vlgt.village_title, vlg.village_title) as village_title_lang");

                            break;

                        case "destinationSite":
                            fields.add("(dsit.site_id) as dsit_site_id");
                            fields.add("(dsit.site_code) as dsit_site_code");
                            fields.add("COALESCE(dsitt.site_title, dsit.site_title) as dsit_site_title_lang");
                            break;

                        case "destinationLocation":
                            fields.add("(dctr.country_id) as dctr_country_id");
                            fields.add("(dctr.country_code) as dctr_country_code");
                            fields.add("COALESCE(dctrt.country_title, dctr.country_title) as dctr_country_title_lang");

                            fields.add("(dprv.province_id) as dprv_province_id");
                            fields.add("(dprv.province_code) as dprv_province_code");
                            fields.add("COALESCE(dprvt.province_title, dprv.province_title) as dprv_province_title_lang");

                            fields.add("(ddst.district_id) as ddst_district_id");
                            fields.add("(ddst.district_code) as ddst_district_code");
                            fields.add("COALESCE(ddstt.district_title, ddst.district_title) as ddst_district_title_lang");

                            fields.add("(dcom.commune_id) as dcom_commune_id");
                            fields.add("(dcom.commune_code) as dcom_commune_code");
                            fields.add("COALESCE(dcomt.commune_title, dcom.commune_title) as dcom_commune_title_lang");

                            fields.add("(dvlg.village_id) as dvlg_village_id");
                            fields.add("(dvlg.village_code) as dvlg_village_code");
                            fields.add("COALESCE(dvlgt.village_title, dvlg.village_title) as dvlg_village_title_lang");

                            break;

                        case "checkPointBy":
                            fields.add("(cacp.check_point_by) as cacp_check_point_by");
                            fields.add("(cacpcpb.username) as cacp_check_point_by_username");
                            fields.add("(cacpcpb.full_name) as cacp_check_point_by_full_name");
                            break;

                        case "checkPointAt":
                            fields.add("cacp.check_point_at");
                            break;

                        case "createdInfo":
                            fields.add("(cacp.created_by) as cacp_created_by");
                            fields.add("(cacpcrb.username) as cacp_created_by_username");
                            fields.add("(cacpcrb.full_name) as cacp_created_by_full_name");
                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cacp.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cacp_created_at");
                            }
                            else {
                                fields.add("(cacp.created_at) as cacp_created_at");
                            }
                            break;

                        case "createdBy":
                            fields.add("(cacp.created_by) as cacp_created_by");
                            fields.add("(cacpcrb.username) as cacp_created_by_username");
                            fields.add("(cacpcrb.full_name) as cacp_created_by_full_name");
                            break;

                        case "createdAt":

                            if (convertTimezoneStatus == 1) {
                                fields.add("(to_char((cacp.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cacp_created_at");
                            }
                            else {
                                fields.add("(cacp.created_at) as cacp_created_at");
                            }
                            break;

                        case "updatedInfo":
                            fields.add("(cacp.updated_by) as cacp_updated_by");
                            fields.add("(cacpupb.username) as cacp_updated_by_username");
                            fields.add("(cacpupb.full_name) as cacp_updated_by_full_name");
                            fields.add("(cacp.updated_at) as cacp_updated_at");
                            break;

                        case "updatedBy":
                            fields.add("(cacp.updated_by) as cacp_updated_by");
                            fields.add("(cacpupb.username) as cacp_updated_by_username");
                            fields.add("(cacpupb.full_name) as cacp_updated_by_full_name");
                            break;

                        case "updatedAt":
                            fields.add("(cacp.updated_at) as cacp_updated_at");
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

                    case "checkPointBy":
                        sort.put("field", "cacp.check_point_by");
                        sortFields.add(sort);
                        break;

                    case "checkPointAt":
                        sort.put("field", "cacp.check_point_at");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "cacp.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cacp.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cacp.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cacp.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCargoCheckPointId(Headers headers, UUID cargoCheckPointId, Boolean isCheckedExist) {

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

    public CargoCheckPoint cargoCheckPointCreateDtoToCargoCheckPoint(CargoCheckPointCreateDto createDto){

        return cargoCheckPointMapStruct.cargoCheckPointCreateDtoToCargoCheckPoint(createDto);
    }

    public CargoCheckPoint cargoCheckPointUpdateDtoToCargoCheckPoint(CargoCheckPointUpdateDto updateDto){

        return cargoCheckPointMapStruct.cargoCheckPointUpdateDtoToCargoCheckPoint(updateDto);
    }

    public void createValidation(Headers headers, CargoCheckPointCreateDto cargoCheckPointCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CargoCheckPointUpdateDto cargoCheckPointUpdateDto){
        //LOGIC HERE
    }
    public CargoCheckPoint data(Headers headers, CargoCheckPoint cargoCheckPoint, Integer updateStatus){

        CargoCheckPoint data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


