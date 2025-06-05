package com.backend.tl1system_fwf_logistics_spring.app.shipmentServiceOption.util;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentServiceOption.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentServiceOption.repository.ShipmentServiceOptionRepository;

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
public class ShipmentServiceOptionUtil {

    private AppUtil appUtil;
    private JdbcTemplate jdbcTemplate;
    private ShipmentServiceOptionRepository shipmentServiceOptionRepository;
    private MsgLocaleUtil msgLocaleUtil;
    private ShipmentServiceOptionMapStruct shipmentServiceOptionMapStruct;

    @Autowired
    public void setAppUtil(AppUtil appUtil) {
        this.appUtil = appUtil;
    }
    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @Autowired
    public void setShipmentServiceOptionRepository(ShipmentServiceOptionRepository shipmentServiceOptionRepository) {
        this.shipmentServiceOptionRepository = shipmentServiceOptionRepository;
    }
    @Autowired
    public void setMsgLocaleUtil(MsgLocaleUtil msgLocaleUtil) {
        this.msgLocaleUtil = msgLocaleUtil;
    }
    @Autowired
    public void setShipmentServiceOptionMapStruct(ShipmentServiceOptionMapStruct shipmentServiceOptionMapStruct) {
        this.shipmentServiceOptionMapStruct = shipmentServiceOptionMapStruct;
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




    public Map<String, Object> generateListingFilter(Headers headers, Integer pageNum, Integer pageSize, boolean isAllRecord, ShipmentServiceOptionFilterDto filterDto){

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


    public Map<String, Object> getSelectionByShipmentServiceOptionId(Headers headers, UUID shipmentServiceOptionId, Boolean isCheckedExist) {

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

    public List<Map<String, Object>> getSelectionByShipmentServiceId(Headers headers, UUID shipmentServiceId) {

        SQL sql = new SQL();

        sql.FROM("shipment_service_option as sso");

        sql.JOIN("shipping_method as shpm on shpm.shipping_method_id = sso.shipping_method_id");
        sql.LEFT_OUTER_JOIN("shipping_method_title as shpmt on shpmt.shipping_method_id = shpm.shipping_method_id and shpmt.lang = '"+ headers.getLanguage() +"' and shpmt.enable_status = 1 and shpmt.deleted_status = 0");

        sql.WHERE("sso.shipment_service_id = " + appUtil.uuidToStringWithQuote(shipmentServiceId));

        sql.AND();
        sql.WHERE("sso.enable_status = 1", "sso.deleted_status = 0");

        sql.SELECT("sso.shipment_service_option_id");
        sql.SELECT("shpm.shipping_method_id");
        sql.SELECT("shpm.shipping_method_code");
        sql.SELECT("COALESCE(shpmt.shipping_method_title, shpm.shipping_method_title) as shipping_method_title_lang");

        RowMapper<Map<String, Object>> mapper = (rs, rowNum) -> {

            Map<String, Object> objMap = new LinkedHashMap<>();
            objMap.put("shipmentServiceOptionId", appUtil.hasColumn(rs, "shipment_service_option_id"));

            Map<String, Object> shippingMethodMap = new LinkedHashMap<>();
            shippingMethodMap.put("shippingMethodId", appUtil.hasColumn(rs, "shipping_method_id"));
            shippingMethodMap.put("shippingMethodCode", appUtil.hasColumn(rs, "shipping_method_code"));
            shippingMethodMap.put("shippingMethodTitle", appUtil.hasColumn(rs, "shipping_method_title_lang"));

            objMap.put("shippingMethod", shippingMethodMap);

            return objMap;
        };

        return jdbcTemplate.query(sql.toString(), mapper);
    }

    public ShipmentServiceOption shipmentServiceOptionCreateDtoToShipmentServiceOption(ShipmentServiceOptionCreateDto createDto){

        return shipmentServiceOptionMapStruct.shipmentServiceOptionCreateDtoToShipmentServiceOption(createDto);
    }

    public ShipmentServiceOption shipmentServiceOptionUpdateDtoToShipmentServiceOption(ShipmentServiceOptionUpdateDto updateDto){

        return shipmentServiceOptionMapStruct.shipmentServiceOptionUpdateDtoToShipmentServiceOption(updateDto);
    }

    public void createValidation(Headers headers, ShipmentServiceOptionCreateDto createDto){
        //LOGIC HERE
    }
    public void updateValidation(Headers headers, ShipmentServiceOptionUpdateDto updateDto){
        //LOGIC HERE
    }
    public ShipmentServiceOption data(Headers headers, ShipmentServiceOption shipmentServiceOption, Integer updateStatus){

        ShipmentServiceOption data = null;

        if (updateStatus == 0){

        }
        else {

        }

        //LOGIC HERE

        return data;
    }
}


