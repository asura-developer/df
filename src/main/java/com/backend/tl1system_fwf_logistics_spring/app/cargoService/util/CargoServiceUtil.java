package com.backend.tl1system_fwf_logistics_spring.app.cargoService.util;

import com.backend.tl1system_fwf_logistics_spring.app.cargoService.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.cargoService.repository.CargoServiceRepository;

import com.backend.tl1system_fwf_logistics_spring.app.cargoServiceOption.util.CargoServiceOptionUtil;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;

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
public class CargoServiceUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private CargoServiceRepository cargoServiceRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private CargoServiceMapStruct cargoServiceMapStruct;
    private CargoServiceOptionUtil cargoServiceOptionUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setCargoServiceRepository(CargoServiceRepository cargoServiceRepository) {
        this.cargoServiceRepository = cargoServiceRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setCargoServiceMapStruct(CargoServiceMapStruct cargoServiceMapStruct) {
        this.cargoServiceMapStruct = cargoServiceMapStruct;
    }
    @Autowired
    public void setCargoServiceOptionUtil(CargoServiceOptionUtil cargoServiceOptionUtil) {
        this.cargoServiceOptionUtil = cargoServiceOptionUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("cgs.cargo_service_id");
        fields.add("cgs.cargo_service_code");
        fields.add("COALESCE(cgst.cargo_service_title, cgs.cargo_service_title) as cargo_service_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers) {

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, CargoServiceFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("cargoServiceCodes", filterDto != null && filterDto.cargoServiceCodes() != null ? filterDto.cargoServiceCodes() : new ArrayList<>());
        filter.put("cargoServiceTitle", filterDto != null ? filterDto.cargoServiceTitle() : null);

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

                            case "serviceStatus":
                               fields.add("cgs.service_status");
                               break;

                            case "activeStatus":
                                fields.add("(" +
                                        "   case " +
                                        "       when cgs.active_at <= now() and (cgs.expire_at > now() or cgs.expire_at is null) " +
                                        "           then 1 " +
                                        "       else 0" +
                                        "   end" +
                                        ") as active_status");
                                break;

                            case "enableStatus":
                                fields.add("cgs.enable_status");
                                break;

                            case "createdInfo":
                                fields.add("(cgs.created_by) as cgs_created_by");
                                fields.add("(cgscrb.username) as cgs_created_by_username");
                                fields.add("(cgscrb.full_name) as cgs_created_by_full_name");
                                if (convertTimezoneStatus == 1) {
                                    fields.add("(to_char((cgs.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cgs_created_at");
                                }
                                else {
                                    fields.add("(cgs.created_at) as cgs_created_at");
                                }
                                break;

                            case "createdBy":
                                fields.add("(cgs.created_by) as cgs_created_by");
                                fields.add("(cgscrb.username) as cgs_created_by_username");
                                fields.add("(cgscrb.full_name) as cgs_created_by_full_name");
                                break;

                            case "createdAt":

                                if (convertTimezoneStatus == 1) {
                                    fields.add("(to_char((cgs.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as cgs_created_at");
                                }
                                else {
                                    fields.add("(cgs.created_at) as cgs_created_at");
                                }
                                break;

                            case "updatedInfo":
                                fields.add("(cgs.updated_by) as cgs_updated_by");
                                fields.add("(cgsupb.username) as cgs_updated_by_username");
                                fields.add("(cgsupb.full_name) as cgs_updated_by_full_name");
                                fields.add("(cgs.updated_at) as cgs_updated_at");
                                break;

                            case "updatedBy":
                                fields.add("(cgs.updated_by) as cgs_updated_by");
                                fields.add("(cgsupb.username) as cgs_updated_by_username");
                                fields.add("(cgsupb.full_name) as cgs_updated_by_full_name");
                                break;

                            case "updatedAt":
                                fields.add("(cgs.updated_at) as cgs_updated_at");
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

                    case "cargoServiceCode":
                        sort.put("field", "cgs.cargo_service_code");
                        sortFields.add(sort);
                        break;

                    case "cargoServiceTitle":
                        sort.put("field", "cargo_service_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "cgs.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "cgs.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "cgs.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "cgs.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByCargoServiceId(Headers headers, UUID cargoServiceId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("cargo_service as cgs");

        sql.LEFT_OUTER_JOIN("cargo_service_title as cgst on cgst.cargo_service_id = cgs.cargo_service_id and cgst.lang = '"+ headers.getLanguage() +"' and cgst.enable_status = 1 and cgst.deleted_status = 0");

        sql.WHERE("cgs.cargo_service_id = " + appUtil.uuidToStringWithQuote(cargoServiceId));

        sql.SELECT("cgs.cargo_service_id");
        sql.SELECT("cgs.cargo_service_code");
        sql.SELECT("COALESCE(cgst.cargo_service_title, cgs.cargo_service_title) as cargo_service_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("cargoServiceId", appUtil.hasColumn(rs, "cargo_service_id"));
            objMap.put("cargoServiceCode", appUtil.hasColumn(rs, "cargo_service_code"));
            objMap.put("cargoServiceTitle", appUtil.hasColumn(rs, "cargo_service_title_lang"));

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
    public Map<String, Object> getByCargoServiceId(Headers headers, UUID cargoServiceId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("cargo_service as cgs");

        sql.LEFT_OUTER_JOIN("cargo_service_title as cgst on cgst.cargo_service_id = cgs.cargo_service_id and cgst.lang = '"+ headers.getLanguage() +"' and cgst.enable_status = 1 and cgst.deleted_status = 0");

        sql.WHERE("cgs.cargo_service_id = " + appUtil.uuidToStringWithQuote(cargoServiceId));

        sql.SELECT("cgs.cargo_service_id");
        sql.SELECT("cgs.cargo_service_code");
        sql.SELECT("COALESCE(cgst.cargo_service_title, cgs.cargo_service_title) as cargo_service_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("cargoServiceId", appUtil.hasColumn(rs, "cargo_service_id"));
            objMap.put("cargoServiceCode", appUtil.hasColumn(rs, "cargo_service_code"));
            objMap.put("cargoServiceTitle", appUtil.hasColumn(rs, "cargo_service_title_lang"));
            objMap.put("cargoServiceOptions", cargoServiceOptionUtil.getSelectionByCargoServiceId(headers, (UUID) appUtil.hasColumn(rs, "cargo_service_id")));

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

    public CargoService cargoServiceCreateDtoToCargoService(CargoServiceCreateDto createDto){

        return cargoServiceMapStruct.cargoServiceCreateDtoToCargoService(createDto);
    }

    public CargoService cargoServiceUpdateDtoToCargoService(CargoServiceUpdateDto updateDto){

        return cargoServiceMapStruct.cargoServiceUpdateDtoToCargoService(updateDto);
    }

    public void createValidation(Headers headers, CargoServiceCreateDto cargoServiceCreateDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, CargoServiceUpdateDto cargoServiceUpdateDto){
        //LOGIC HERE
    }
    public CargoService data(Headers headers, CargoService cargoService, Integer updateStatus){

        CargoService data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


