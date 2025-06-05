package com.backend.tl1system_fwf_logistics_spring.app.shipmentService.util;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentService.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentService.repository.ShipmentServiceRepository;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentServiceOption.util.ShipmentServiceOptionUtil;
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

import java.util.*;

@Component
public class ShipmentServiceUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ShipmentServiceRepository shipmentServiceRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ShipmentServiceMapStruct shipmentServiceMapStruct;
    private ShipmentServiceOptionUtil shipmentServiceOptionUtil;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setShipmentServiceRepository(ShipmentServiceRepository shipmentServiceRepository) {
        this.shipmentServiceRepository = shipmentServiceRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setShipmentServiceMapStruct(ShipmentServiceMapStruct shipmentServiceMapStruct) {
        this.shipmentServiceMapStruct = shipmentServiceMapStruct;
    }
    @Autowired
    public void setShipmentServiceOptionUtil(ShipmentServiceOptionUtil shipmentServiceOptionUtil) {
        this.shipmentServiceOptionUtil = shipmentServiceOptionUtil;
    }

    private List<String> listingDefaultFields(Headers headers){

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        // Default Field
        fields.add("ssv.shipment_service_id");
        fields.add("ssv.shipment_service_code");
        fields.add("COALESCE(ssvt.shipment_service_title, ssv.shipment_service_title) as shipment_service_title_lang");

        return fields;
    }
    private List<String> listingAllFields(Headers headers) {

        String language = appUtil.getLanguage(headers);
        List<String> fields = new ArrayList<>();

        fields = listingDefaultFields(headers);

        return fields;
    }

    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ShipmentServiceFilterDto filterDto){

        Map<String, Object> filter = new LinkedHashMap<>();
        filter.put("search", filterDto != null ? filterDto.search() : null);

        //** SAMPLE CHECK NULL VALUE
        filter.put("shipmentServiceCodes", filterDto != null && filterDto.shipmentServiceCodes() != null ? filterDto.shipmentServiceCodes() : new ArrayList<>());
        filter.put("shipmentServiceTitle", filterDto != null ? filterDto.shipmentServiceTitle() : null);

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
                               fields.add("ssv.service_status");
                               break;

                            case "activeStatus":
                                fields.add("(" +
                                        "   case " +
                                        "       when ssv.active_at <= now() and (ssv.expire_at > now() or ssv.expire_at is null) " +
                                        "           then 1 " +
                                        "       else 0" +
                                        "   end" +
                                        ") as active_status");
                                break;

                            case "enableStatus":
                                fields.add("ssv.enable_status");
                                break;

                            case "createdInfo":
                                fields.add("(ssv.created_by) as ssv_created_by");
                                fields.add("(ssvcrb.username) as ssv_created_by_username");
                                fields.add("(ssvcrb.full_name) as ssv_created_by_full_name");
                                if (convertTimezoneStatus == 1) {
                                    fields.add("(to_char((ssv.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ssv_created_at");
                                }
                                else {
                                    fields.add("(ssv.created_at) as ssv_created_at");
                                }
                                break;

                            case "createdBy":
                                fields.add("(ssv.created_by) as ssv_created_by");
                                fields.add("(ssvcrb.username) as ssv_created_by_username");
                                fields.add("(ssvcrb.full_name) as ssv_created_by_full_name");
                                break;

                            case "createdAt":

                                if (convertTimezoneStatus == 1) {
                                    fields.add("(to_char((ssv.created_at at time zone 'utc' at time zone '" + headers.getTimezone() + "'), 'YYYY-MM-DD HH24:MI:SS')) as ssv_created_at");
                                }
                                else {
                                    fields.add("(ssv.created_at) as ssv_created_at");
                                }
                                break;

                            case "updatedInfo":
                                fields.add("(ssv.updated_by) as ssv_updated_by");
                                fields.add("(ssvupb.username) as ssv_updated_by_username");
                                fields.add("(ssvupb.full_name) as ssv_updated_by_full_name");
                                fields.add("(ssv.updated_at) as ssv_updated_at");
                                break;

                            case "updatedBy":
                                fields.add("(ssv.updated_by) as ssv_updated_by");
                                fields.add("(ssvupb.username) as ssv_updated_by_username");
                                fields.add("(ssvupb.full_name) as ssv_updated_by_full_name");
                                break;

                            case "updatedAt":
                                fields.add("(ssv.updated_at) as ssv_updated_at");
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

                    case "shipmentServiceCode":
                        sort.put("field", "ssv.shipment_service_code");
                        sortFields.add(sort);
                        break;

                    case "shipmentServiceTitle":
                        sort.put("field", "shipment_service_title_lang");
                        sortFields.add(sort);
                        break;

                    case "createdBy":
                        sort.put("field", "ssv.created_by");
                        sortFields.add(sort);
                        break;

                    case "createdAt":
                        sort.put("field", "ssv.created_at");
                        sortFields.add(sort);
                        break;

                    case "updatedBy":
                        sort.put("field", "ssv.updated_by");
                        sortFields.add(sort);
                        break;

                    case "updatedAt":
                        sort.put("field", "ssv.updated_at");
                        sortFields.add(sort);
                        break;

                    default:
                        break;
                }

            }
        }

        return sortFields;
    }


    public Map<String, Object> getSelectionByShipmentServiceId(Headers headers, UUID shipmentServiceId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("shipment_service as ssv");

        sql.LEFT_OUTER_JOIN("shipment_service_title as ssvt on ssvt.shipment_service_id = ssv.shipment_service_id and ssvt.lang = '"+ headers.getLanguage() +"' and ssvt.enable_status = 1 and ssvt.deleted_status = 0");

        sql.WHERE("ssv.shipment_service_id = " + appUtil.uuidToStringWithQuote(shipmentServiceId));

        sql.SELECT("ssv.shipment_service_id");
        sql.SELECT("ssv.shipment_service_code");
        sql.SELECT("COALESCE(ssvt.shipment_service_title, ssv.shipment_service_title) as shipment_service_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("shipmentServiceId", appUtil.hasColumn(rs, "shipment_service_id"));
            objMap.put("shipmentServiceCode", appUtil.hasColumn(rs, "shipment_service_code"));
            objMap.put("shipmentServiceTitle", appUtil.hasColumn(rs, "shipment_service_title_lang"));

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
    public Map<String, Object> getByShipmentServiceId(Headers headers, UUID shipmentServiceId, Boolean isCheckedExist) {

        SQL sql = new SQL();

        sql.FROM("shipment_service as ssv");

        sql.LEFT_OUTER_JOIN("shipment_service_title as ssvt on ssvt.shipment_service_id = ssv.shipment_service_id and ssvt.lang = '"+ headers.getLanguage() +"' and ssvt.enable_status = 1 and ssvt.deleted_status = 0");

        sql.WHERE("ssv.shipment_service_id = " + appUtil.uuidToStringWithQuote(shipmentServiceId));

        sql.SELECT("ssv.shipment_service_id");
        sql.SELECT("ssv.shipment_service_code");
        sql.SELECT("COALESCE(ssvt.shipment_service_title, ssv.shipment_service_title) as shipment_service_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();

            objMap.put("shipmentServiceId", appUtil.hasColumn(rs, "shipment_service_id"));
            objMap.put("shipmentServiceCode", appUtil.hasColumn(rs, "shipment_service_code"));
            objMap.put("shipmentServiceTitle", appUtil.hasColumn(rs, "shipment_service_title_lang"));
            objMap.put("shipmentServiceOptions", shipmentServiceOptionUtil.getSelectionByShipmentServiceId(headers, (UUID) appUtil.hasColumn(rs, "shipment_service_id")));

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

    public ShipmentService shipmentServiceCreateDtoToShipmentService(ShipmentServiceCreateDto createDto){

        return shipmentServiceMapStruct.shipmentServiceCreateDtoToShipmentService(createDto);
    }

    public ShipmentService shipmentServiceUpdateDtoToShipmentService(ShipmentServiceUpdateDto updateDto){

        return shipmentServiceMapStruct.shipmentServiceUpdateDtoToShipmentService(updateDto);
    }

    public void createValidation(Headers headers, ShipmentServiceCreateDto createDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ShipmentServiceUpdateDto updateDto){
        //LOGIC HERE
    }
    public ShipmentService data(Headers headers, ShipmentService shipmentService, Integer updateStatus){

        ShipmentService data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


